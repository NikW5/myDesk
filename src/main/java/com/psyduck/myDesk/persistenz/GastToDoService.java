
package com.psyduck.myDesk.persistenz;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

@Service
@SessionScope
public class GastToDoService {

    private final List<ToDo> aufgaben = new ArrayList<>();

    public List<ToDo> getAufgaben() {
        return aufgaben;
    }

    public void hinzufuegen(ToDo aufgabe) {
        aufgaben.add(aufgabe);
    }

    public void loeschen(ToDo aufgabe) {
        aufgaben.remove(aufgabe);
    }

    public void leeren() {
        aufgaben.clear();
    }
}
