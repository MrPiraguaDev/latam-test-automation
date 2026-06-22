package com.greensqa.automation.screenplay.actors;

import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.actors.OnStage;
import net.serenitybdd.screenplay.actors.OnlineCast;

public final class UserActor {

    private static final String NAME = "Pasajero";

    private UserActor() {}

    public static Actor enterStage() {
        OnStage.setTheStage(new OnlineCast());
        return OnStage.theActorCalled(NAME);
    }

    public static Actor inSpotlight() {
        return OnStage.theActorInTheSpotlight();
    }
}
