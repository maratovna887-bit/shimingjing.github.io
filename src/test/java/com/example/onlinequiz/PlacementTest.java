package com.example.onlinequiz;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

class PlacementTest {
    @Test void earlyFinishCountsOnlyAnsweredQuestions(){
        var a=new PlacementAttempt();
        for(int i=0;i<16;i++)a.answers+=Placement.bank.get(i).correct();
        Placement.evaluate(a,0,true);
        assertThat(a.level).isEqualTo("B1");
        assertThat(a.scores).isEqualTo("100,100,100,100");
    }
    @Test void incompleteFirstBandHasNoEstimate(){
        var a=new PlacementAttempt();
        a.answers="0120";
        Placement.evaluate(a,0,true);
        assertThat(a.level).isNull();
    }
    PlacementAttempt take(int known, int weakSkill){
        var a=new PlacementAttempt();
        for(int n=0;n<Placement.bank.size()&&a.finished==null;n++){
            var q=Placement.bank.get(n);
            a.answers+=(q.correct()+(n/5<known&&n%5!=weakSkill?0:1))%3;
            Placement.evaluate(a,9);
        }
        return a;
    }
    @Test void beginnerStopsEarly(){
        var a=take(0,-1);
        assertThat(a.answers).hasSize(10);
        assertThat(a.level).isEqualTo("A1");
    }
    @Test void advancedIsOfferedAvailablePractice(){
        var a=take(6,-1);
        assertThat(a.answers).hasSize(30);
        assertThat(a.scores).isEqualTo("100,100,100,100");
        assertThat(a.level).isEqualTo("C2");
        assertThat(a.recommended).isEqualTo("B1");
        assertThat(a.startStep).isEqualTo(9);
    }
    @Test void weakListeningChangesRecommendation(){
        assertThat(take(6,3).level).isEqualTo("A2");
    }
    @Test void bandsAreReachable(){
        for(int i=1;i<=6;i++)assertThat(take(i,-1).level).isEqualTo(Placement.levels.get(i-1));
    }
}
