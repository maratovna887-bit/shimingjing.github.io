package com.example.onlinequiz;

import jakarta.persistence.*;
import java.util.*;
import java.time.LocalDate;
import java.security.Principal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.onlinequiz.repository.UserRepository;

@Entity
class Diver {
    @Id public Long id;
    @Version public Long revision;
    public int step, xp, pearls, mistakes, streak, owned, placed;
    public boolean missed;
    public LocalDate lastDive;
    public boolean visible(int i){return (placed & (1<<i))!=0;}
    public boolean has(int i){return (owned & (1<<i))!=0;}
}
interface Divers extends JpaRepository<Diver,Long> {
    List<Diver> findTop10ByOrderByXpDesc();
}

@Service
@Transactional
class Journey {
    record Task(String prompt,String solution,String other) {
        public List<String> options(){
            var options=new ArrayList<>(List.of(solution,other));
            Collections.shuffle(options);
            return options;
        }
    }
    record Unit(String name,List<Task> tasks){}
    static final List<Unit> route=List.of(
        new Unit("Friendship Reef",List.of(new Task("I can keep five balls in the air. What is this skill?","juggling","painting"),new Task("I am good ___ juggling.","at","in"),new Task("She ___ five balls every day.","juggles","juggle"))),
        new Unit("Media Island",List.of(new Task("I read the dialogue at the bottom of the screen.","subtitles","dubbing"),new Task("I prefer reading ___ listening.","to","than"),new Task("We ___ to watch dubbed films.","used","use"))),
        new Unit("Future Ocean",List.of(new Task("Two families exchange homes for a holiday. A house ___","swap","loan"),new Task("We ___ flying to London tomorrow.","are","is"),new Task("If it rains, we ___ stay inside.","will","would"))),
        new Unit("Debate Bay",List.of(new Task("A man claims to be a pilot. He is lying. He is a ___.","fraud","witness"),new Task("He ___ around the world last year.","travelled","travels"),new Task("By twenty-one he ___ already fooled many people.","had","has"))),
        new Unit("Hobby Lagoon",List.of(new Task("You need a board and waves for this sport.","surfing","cycling"),new Task("We ___ karate on Fridays.","do","play"),new Task("Would you like to ___ skiing?","go","do"))),
        new Unit("Discovery Deep",List.of(new Task("Ko Samui is surrounded by water. It is an ___.","island","valley"),new Task("I ___ this photo at noon.","took","taken"),new Task("The picture was ___ in Thailand.","taken","took"))),
        new Unit("Knowledge Kingdom",List.of(new Task("A musician hits these with sticks.","drums","flutes"),new Task("I have played ___ I was five.","since","for"),new Task("She has studied music ___ seven years.","for","since"))),
        new Unit("Emotion Ocean",List.of(new Task("I had doubts and changed my ___.","mind","brain"),new Task("I was ___ by the news.","surprised","surprising"),new Task("The news itself was ___.","surprising","surprised"))),
        new Unit("Career Coast",List.of(new Task("A conversation with a possible employer is an ___.","interview","invoice"),new Task("She applied ___ the job.","for","at"),new Task("He asked where I ___ before.","had worked","have work"))),
        new Unit("Memory Atlantis",List.of(new Task("A monument built to remember someone is a ___.","memorial","market"),new Task("Have you ___ been there?","ever","yet"),new Task("I remember ___ the fountain as a child.","seeing","see"))));
    static final List<String> decor=List.of("CoralGardenProp","MagicalPlantProp","TreasureChestProp","BubbleClusterProp",
            "chair","lamp","books","plant","harp","globe","crown");
    final UserRepository users;
    final Divers divers;
    @Value("${ocean.answer:10}") int answer;
    @Value("${ocean.lesson:50}") int lesson;
    @Value("${ocean.boss:500}") int boss;
    Journey(UserRepository users,Divers divers){this.users=users;this.divers=divers;}
    String displayName(Long id){return users.findById(id).orElseThrow().getUsername();}
    List<List<Object>> leaders(){
        return divers.findTop10ByOrderByXpDesc().stream()
            .map(x->List.<Object>of(displayName(x.id),x.xp)).toList();
    }
    Diver profile(String email){
        Long id=users.findByEmail(email).orElseThrow().getId();
        return divers.findById(id).orElseGet(()->{
            Diver d=new Diver();d.id=id;return divers.save(d);
        });
    }
    String check(String email,int step,String response){
        Diver d=profile(email);
        if(step<0||step>d.step||step>=route.size()*3)return "locked";
        Task task=route.get(step/3).tasks.get(step%3);
        if(!task.solution.equalsIgnoreCase(response.strip())){
            if(step==d.step){d.missed=true;d.mistakes++;}
            return "retry";
        }
        if(step<d.step)return "good";
        d.step++;
        d.xp+=answer;
        if(d.step%3==0){
            d.xp+=boss+200+(d.missed?lesson:75);
            d.pearls+=130+(d.missed?5:10);
            d.missed=false;
            var today=LocalDate.now();
            if(!today.equals(d.lastDive)){
                d.streak=today.minusDays(1).equals(d.lastDive)?d.streak+1:1;
                d.lastDive=today;
                d.xp+=100; d.pearls+=15;
                if(d.streak==7){d.xp+=150;d.pearls+=50;}
                if(d.streak==30){d.xp+=1000;d.pearls+=200;}
            }
        }
        return "good";
    }
    String toggle(String email,int index){
        Diver d=profile(email);
        if(index<0||index>=decor.size())return "locked";
        int bit=1<<index,price=40*(index%4+1);
        if((d.owned&bit)==0){
            if(d.pearls<price)return "poor";
            d.pearls-=price;d.owned|=bit;
        }
        d.placed^=bit;
        return "saved";
    }
}

@Controller
class Ocean {
    final Journey journey;
    Ocean(Journey journey){this.journey=journey;}
    @GetMapping("/ocean")
    String map(){return "redirect:/ocean-map";}
    @PostMapping("/answer")
    String answer(Principal p,@RequestParam int step,@RequestParam String response,RedirectAttributes flash){
        String status=journey.check(p.getName(),step,response);
        flash.addFlashAttribute("status",status);
        return "redirect:/ocean"+(status.equals("retry")?"?at="+step:"")+"#lesson";
    }
    @PostMapping("/decorate")
    String decorate(Principal p,@RequestParam int item,RedirectAttributes flash){
        flash.addFlashAttribute("shopStatus",journey.toggle(p.getName(),item));
        return "redirect:/home?status="+flash.getFlashAttributes().get("shopStatus");
    }
}
