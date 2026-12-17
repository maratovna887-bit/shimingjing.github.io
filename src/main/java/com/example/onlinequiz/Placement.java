package com.example.onlinequiz;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

@Entity
class LearningProfile {
    @Id public Long id;
    @Version public Long revision;
    public String lang,goal,course;
    public int target, basics;
    public java.time.LocalDate practiceDay;
    public int practiceMask;
    public Long attempt;
}
interface Profiles extends JpaRepository<LearningProfile,Long>{}

@Entity
class PlacementAttempt {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Version public Long revision;
    public Long learner;
    public String answers="",level,recommended;
    public LocalDateTime finished;
    public int startStep;
    public String scores;
}
interface Attempts extends JpaRepository<PlacementAttempt,Long>{}

@Entity
class LessonReport {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public Long learner;
    public int position,errors,xp,pearls;
    public LocalDateTime started,finished;
}
interface Reports extends JpaRepository<LessonReport,Long>{
    Optional<LessonReport> findFirstByLearnerAndPositionOrderByIdDesc(Long learner,int position);
    List<LessonReport> findByLearnerOrderByIdDesc(Long learner);
}

class Placement {
    static final List<String> levels=List.of("A1","A2","B1","B2","C1","C2");
    static final List<String> skills=List.of("vocabulary","grammar","reading","listening","grammar");
    record Question(String text,List<String> choices,int correct){}
    static Question parse(String row){
        var a=row.split("\\|");
        int offset=Math.floorMod(a[0].hashCode(),3);
        var opts=new ArrayList<>(List.of(a[1],a[2],a[3]));
        Collections.rotate(opts,offset);
        return new Question(a[0],opts,offset);
    }
    static final List<Question> bank="""
A baby cat is a …|kitten|puppy|calf
I ___ from Kazakhstan.|am|is|are
Tom is six. His sister is ten. Who is older?|His sister|Tom|They are the same age
What colour is the house?|Yellow|Blue|Red
We eat dinner ___ night.|at|on|to
The opposite of expensive is …|cheap|high|heavy
They ___ the film yesterday.|saw|see|seen
Open daily except Monday. When is the shop closed?|Monday|Sunday|Friday
How did they get home?|On foot|By bus|By car
How ___ water do we need?|much|many|few
To postpone a meeting means to …|hold it later|cancel it forever|start it early
I have lived here ___ 2020.|since|for|during
Mia left before the speech began. What did she miss?|The speech|Her flight|Her train
When did the train arrive?|8.15|7.45|8.30
If I ___ more time, I would travel.|had|have|will have
A plausible explanation is …|believable|absurd|certain
By next May I ___ my degree.|will have completed|completed|am completing yesterday
Despite record sales, higher costs wiped out the gains. What happened?|Profits did not improve|Sales collapsed|Costs fell
Why did the speaker change plans?|The price|The weather|A strike
She insisted on ___ the bill.|paying|pay|to pay
The policy was rescinded. It was …|revoked|renewed|enforced
Rarely ___ such a convincing argument.|have I heard|I have heard|I heard
The review praised the ambition but lamented the execution. Its verdict was …|mixed|unreservedly positive|indifferent
What happened to the project?|It was put on hold|It received a grant|It was completed
He spoke as though he ___ the incident himself, but he had been abroad.|had witnessed|witnesses|will witness
An anodyne statement is deliberately …|inoffensive|incendiary|cryptic
___ it not for the proviso, the agreement would stand.|Were|Should|Had
The report is nothing if not meticulous, though its premise remains tenuous. What is challenged?|The underlying assumption|The attention to detail|The length
What does the speaker imply?|A tactful objection|Unqualified admiration|No opinion
No sooner had the ink dried ___ the dispute resumed.|than|when|then
""".lines().map(Placement::parse).toList();
    static final List<Question> basics="""
Hello! My ___ is Ali.|name|book|red
This is ___ apple.|an|a|two
Anna has a dog. What animal does she have?|A dog|A cat|A bird
One person, two ___.|people|person|peoples
We ___ at school.|are|am|is
I like tea. I do not like milk. What do I like?|Tea|Milk|Juice
I need to borrow a book. I go to the ___.|library|bakery|bank
Last week we ___ to the coast.|went|go|going
The café closes at five. Can I order at six?|No|Yes|Only at six
The opposite of noisy is ___.|quiet|bright|cold
My bag is ___ than yours.|heavier|heavy|heaviest
Ben took his umbrella because it was raining. Why?|To stay dry|To swim|To sleep
""".lines().map(Placement::parse).toList();

    // Five items per band. Stop after two consecutive weak bands.
    static void evaluate(PlacementAttempt a,int next){
        evaluate(a,next,false);
    }
    static void evaluate(PlacementAttempt a,int next,boolean finish){
        int n=a.answers.length();
        if(n<5||(!finish&&n%5!=0))return;
        int[] passed=new int[6], points=new int[4], possible=new int[4];
        for(int i=0;i<n;i++){
            int skill=i%5==4?1:i%5,band=i/5;
            possible[skill]+=band+1;
            if(a.answers.charAt(i)-'0'==bank.get(i).correct()){
                passed[band]++;
                points[skill]+=band+1;
            }
        }
        int last=n/5-1;
        if(!finish&&n<30 && (last<1||passed[last]>=3||passed[last-1]>=3))return;
        int rank=0;
        for(int i=1;i<=last;i++)
            if(passed[i]>=4 && passed[i-1]>=3)rank=i;
        var scores=new StringJoiner(",");
        for(int i=0;i<4;i++){
            scores.add(Integer.toString(100*points[i]/possible[i]));
            if(points[i]*3<possible[i])rank=Math.min(rank,1);
        }
        a.scores=scores.toString();
        a.level=levels.get(rank);
        a.recommended=levels.get(Math.min(rank,2));
        a.startStep=rank<2?rank*6:Math.min(next,29);
        a.finished=LocalDateTime.now();
    }
}
