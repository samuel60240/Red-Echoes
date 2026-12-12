package com.redechoes.options;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

public class SettingsObserverTest {
    static Setting<Integer> aIntegerSetting = new Setting<Integer>("aIntegerSetting", 50, v -> v >= 0 && v <= 100 );
    static SettingsRegistry registry;
    static SomeConcreteObserver observer;

    @BeforeAll
    static void setUp(){
        registry = new SettingsRegistry(List.of(aIntegerSetting));
        observer = new SomeConcreteObserver();
    }

    @Test
    void subscribe_and_notifyObserversTest(){
        registry.subscribe(observer);
        registry.getSetting("aIntegerSetting").set(100);
        registry.notifyObservers();
        assertEquals(100, observer.myValue);

    }

    @Test
    void unsubscribeTest(){
        registry.subscribe(observer);
        registry.getSetting("aIntegerSetting").set(100);
        registry.unsubscribe(observer);
        registry.notifyObservers();
        assertEquals(50, observer.myValue);

    }

    @AfterEach
    void reset(){
        registry = new SettingsRegistry(List.of(aIntegerSetting));
        observer.myValue = 50;
    }

        /*
      + unsubscribe(SettingsObserver) : void
    * */
}

class SomeConcreteObserver implements SettingsObserver{
    int myValue = 50;
    String myKey = "aIntegerSetting";
    @Override
    public void update(List<Setting<?>> changed) {
        for (var s : changed){
            if(s.getKey().equals(myKey)) myValue = (Integer) s.getValue();
        }
    }
}
