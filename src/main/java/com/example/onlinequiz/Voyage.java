package com.example.onlinequiz;

import jakarta.servlet.http.*;
import java.security.Principal;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.ui.Model;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Controller
@Transactional
class Voyage {
    private final Journey journey;
    private final Profiles profiles;
    private final Attempts attempts;
    private final Reports reports;
    private final CookieLocaleResolver languages;
    Voyage(Journey j,Profiles p,Attempts a,Reports r,CookieLocaleResolver l){
        journey=j;profiles=p;attempts=a;reports=r;languages=l;
    }
    private LearningProfile profile(Diver d){
        return profiles.findById(d.id).orElseGet(()->{
            var f=new LearningProfile(); f.id=d.id;
            return profiles.save(f);
        });
    }
    private PlacementAttempt attempt(LearningProfile f){
        return f.attempt==null?null:attempts.findById(f.attempt).orElseThrow();
    }
    private static void require(boolean ok){
        if(!ok)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
    }
    private static final String HOME="redirect:/dashboard";
    @GetMapping({"/dashboard","/onboarding","/placement-test","/placement-result","/ocean-map",
        "/vocabulary","/grammar","/listening","/reading","/writing","/speaking","/practice",
        "/achievements","/daily-quests","/leaderboard","/shop","/home","/inventory","/profile",
        "/settings","/lesson/{id}","/lesson/{id}/result","/worlds","/foundation"})
    String view(Principal user,Model model,HttpServletRequest req,HttpServletResponse res,
                @PathVariable(required=false) Integer id,@RequestParam(required=false) Integer qIndex,Locale locale){
        var d=journey.profile(user.getName());
        var f=profile(d);
        String path=req.getRequestURI().substring(req.getContextPath().length()+1);
        if(f.lang==null||req.getParameter("locale")!=null)
            f.lang=List.of("ru","kk","en").contains(locale.getLanguage())?locale.getLanguage():"kk";
        if(!f.lang.equals(locale.getLanguage()))languages.setLocale(req,res,Locale.forLanguageTag(f.lang));
        var a=attempt(f);
        if(f.course==null&&!List.of("onboarding","placement-test","placement-result").contains(path))
            return "redirect:/onboarding";
        Map<String,Object> data=new HashMap<>();
        data.put("admin",req.isUserInRole("ADMIN")); data.put("path",path); data.put("f",f); data.put("d",d);
        data.put("name",journey.displayName(d.id));
        data.put("units",Journey.route.stream().map(Journey.Unit::name).toList());
        var history=reports.findByLearnerOrderByIdDesc(d.id);
        int basicCount=LocalDate.now().equals(f.practiceDay)?Integer.bitCount(f.practiceMask):0;
        data.put("today",basicCount+history.stream().filter(r->r.finished!=null&&r.finished.toLocalDate().equals(LocalDate.now())).map(r->r.position).distinct().count());
        data.put("daily",LocalDate.now().equals(d.lastDive));
        data.put("errors",history.stream().filter(r->r.errors>0).map(r->r.position).distinct().toList());
        if(a!=null&&a.finished!=null)data.put("assessment",a);
        if(path.equals("placement-test")){
            if(a==null||a.finished!=null)return "redirect:/onboarding";
            int n=qIndex==null?a.answers.length():qIndex;
            require(n>=0&&n<=a.answers.length());
            data.put("answered",a.answers.length());
            if(n<a.answers.length())data.put("selected",a.answers.charAt(n)-'0');
            var q=Placement.bank.get(n);
            data.put("n",n);data.put("question",q.text());data.put("choices",q.choices());
            data.put("skill",Placement.skills.get(n%5));
        }
        if(path.equals("placement-result")&&(a==null||a.finished==null))return "redirect:/onboarding";
        if(path.equals("foundation")&&f.basics<12){
            var q=Placement.basics.get(f.basics);
            data.put("question",q.text());data.put("choices",q.choices());
        }
        if(id!=null){
            if(id<0||id>Math.min(29,d.step))return "redirect:/ocean-map";
            var report=reports.findFirstByLearnerAndPositionOrderByIdDesc(d.id,id).orElse(null);
            if(path.endsWith("/result")){
                if(report==null||report.finished==null)return "redirect:/lesson/"+id;
                data.put("seconds",Duration.between(report.started,report.finished).getSeconds());
            }else{
                if(report==null||report.finished!=null){
                    report=new LessonReport();report.learner=d.id;report.position=id;
                    report.started=LocalDateTime.now();reports.save(report);
                }
                var q=Journey.route.get(id/3).tasks().get(id%3);
                data.put("question",q.prompt()); data.put("choices",q.options());
            }
            data.put("report",report);
        }
        if(path.equals("leaderboard"))
            data.put("leaders",journey.leaders());
        model.addAttribute("state",data);
        return "voyage";
    }
    @PostMapping("/begin")
    String begin(Principal user,@RequestParam String goal,@RequestParam int target,@RequestParam String mode){
        var f=profile(journey.profile(user.getName()));
        require(List.of("travel","study","career").contains(goal)&&List.of(1,2,3).contains(target));
        f.goal=goal;f.target=target;
        if(mode.equals("test")){
            var a=new PlacementAttempt();a.learner=f.id;f.attempt=attempts.save(a).id;
            return "redirect:/placement-test";
        }
        if(mode.equals("skip")){f.course="A1";f.basics=0;}
        return HOME;
    }
    @PostMapping("/placement-test")
    String place(Principal user,@RequestParam long attempt,@RequestParam int n,
                 @RequestParam(required=false) Integer choice,@RequestParam(defaultValue="false") boolean finish){
        var d=journey.profile(user.getName());
        var a=attempt(profile(d));
        require(a!=null&&a.id==attempt&&a.finished==null&&n>=0&&n<=a.answers.length());
        require(choice!=null||finish);
        if(choice!=null){
            require(choice>=0&&choice<3);
            a.answers=a.answers.substring(0,n)+choice+a.answers.substring(Math.min(n+1,a.answers.length()));
        }
        if(finish&&a.answers.length()<5){
            var f=profile(d);
            if(f.course==null)f.course="A1";
            a.finished=LocalDateTime.now();
            f.attempt=null;
            return HOME;
        }
        if(!finish&&n+1<a.answers.length())return "redirect:/placement-test?qIndex="+(n+1);
        Placement.evaluate(a,d.step,finish);
        return a.finished==null?"redirect:/placement-test":"redirect:/placement-result";
    }
    @PostMapping("/course")
    String course(Principal user,@RequestParam String level){
        var f=profile(journey.profile(user.getName()));
        require(List.of("A1","A2","B1").contains(level)&&f.goal!=null);
        f.course=level;
        if(!level.equals("B1"))f.basics=level.equals("A1")?0:6;
        return HOME;
    }
    @PostMapping("/foundation")
    String foundation(Principal user,@RequestParam int n,@RequestParam int choice){
        var f=profile(journey.profile(user.getName()));
        require(f.course!=null&&n==f.basics&&n<12);
        if(Placement.basics.get(n).correct()!=choice)return "redirect:/foundation?retry";
        if(!LocalDate.now().equals(f.practiceDay)){
            f.practiceDay=LocalDate.now();
            f.practiceMask=0;
        }
        f.practiceMask|=1<<n;
        f.basics++;
        if(f.basics==6)f.course="A2";
        return "redirect:/foundation?good";
    }
    @PostMapping("/lesson/{id}")
    String answer(Principal user,@PathVariable int id,@RequestParam long token,@RequestParam String response){
        var d=journey.profile(user.getName());
        var r=reports.findFirstByLearnerAndPositionOrderByIdDesc(d.id,id)
            .orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST));
        require(r.id==token&&r.finished==null&&id<=d.step);
        int before=d.xp,balance=d.pearls;
        String status=journey.check(user.getName(),id,response);
        if(!status.equals("good")){r.errors++;return "redirect:/lesson/"+id+"?retry";}
        r.xp=d.xp-before;r.pearls=d.pearls-balance;r.finished=LocalDateTime.now();
        return "redirect:/lesson/"+id+"/result";
    }
    @GetMapping("/admin")
    String admin(){return "redirect:/admin/questions";}
}
