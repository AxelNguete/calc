package levi.calcolatrice.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import levi.calcolatrice.model.Expression;
import levi.calcolatrice.model.ExpressionException;
import levi.calcolatrice.model.Frazione;

import java.util.ArrayList;

public class MainController {

    @FXML
    public Label operazione;
    @FXML
    public Button back;

    private ArrayList<String> dati = new ArrayList<>();

    public void initialize() {
        dati.add("");
        operazione.setText("");
        back.setDisable(true);
    }

    public void modifica(ActionEvent actionEvent) {
        String n = ((Button) actionEvent.getSource()).getText();
        String last = dati.getLast();


        if ("+-x:^".contains(n)) {


            if (n.equals("-")) {
                // Se l'ultimo è un operatore o "(" o è l'inizio quindi -
                if ("+-x:^(".contains(last) || last.equals("")) {
                    dati.add(n);
                    aggiorna();
                    return;
                }
            }

            // Evita due operatori consecutivi (tranne il meno)
            if ("+-x:^".contains(last)) return;

            dati.add(n);
        }


        else if (n.equals("(")) {
            dati.add(n);
        }


        else if (n.equals(")")) {
            dati.add(n);
        }


        else {
            dati.add(n);
        }

        aggiorna();
    }



    public void risolvi() {
        try {
            String expr = operazione.getText()
                    .replace("x", "*")
                    .replace(":", "/");

            Expression e = new Expression(expr);

            e.scanner();
            e.parser();
            e.toRPN();
            e.calcRPN();

            Frazione risultato = e.getRisultato();
            operazione.setText(risultato.toString());

            dati.clear();
            dati.add("");
            dati.add(risultato.toString());


        } catch (ExpressionException ex) {
            operazione.setText("Errore: " + ex.getMessage());
        } catch (Exception ex) {
            operazione.setText("Errore");
        }

    }

    public void indietro() {
        dati.remove(dati.getLast());
        aggiorna();
    }

    public void cancella() {
        dati.clear();
        dati.add("");
        aggiorna();
    }

    public void aggiorna() {
        StringBuilder s = new StringBuilder();
        for (String n : dati) s.append(n);
        operazione.setText(s.toString());

        back.setDisable(dati.size() <= 1);
    }
}