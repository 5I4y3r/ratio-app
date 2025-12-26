package com.project.ratio_app.util;


import com.project.ratio_app.model.Currency;
import com.project.ratio_app.model.RatioChecker;
import com.project.ratio_app.model.User;
import com.project.ratio_app.ratioChecker.TriggerCondition;

public class RatioCheckerCreator {
    
    public static RatioChecker createRatioChecker(User user, Currency c1, Long amount1, Currency c2, Long amount2, TriggerCondition tc){
        return RatioChecker.builder()
            .user(user)
            .currencyNumerator(c1)
            .minorUnitAmount1(amount1)
            .currencyDenominator(c2)
            .minorUnitAmount2(amount2)
            .triggerCondition(tc)
            .lastMessageMoment(null)
            .cooldownMinutes(15L)
            .build();  
    }

    public static RatioChecker createRatioChecker(User user, Currency c1, Long amount1, Currency c2, Long amount2, 
        TriggerCondition tc, String name){
        RatioChecker ratioChecker = createRatioChecker(user, c1, amount1, c2, amount2, tc);
        ratioChecker.setName(name);
        return ratioChecker;
    }
}
