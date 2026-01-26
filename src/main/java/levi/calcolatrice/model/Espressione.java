package levi.calcolatrice.model;

import java.util.ArrayList;
import java.util.Stack;

public class Espressione {
    private String inputExpr;
    ArrayList tokensList;
    private ArrayList<Object> rpn;
    Stack<Object> output = new ArrayList<>();
    Stack<Object> operatori = new Stack<>();

    public Espressione(String inputExpr) {
        this.inputExpr = inputExpr;
    }

    public void scanner() throws ExpressionException {
        long numero = 0;
        boolean inLetturaNumero = false;
        for (char carattere : inputExpr.toCharArray()) {
            switch (carattere) {
                case '(':
                    tokensList.add(Parentesi.PARENTESI_APERTA);
                    break;
                case ')':
                    tokensList.add(Parentesi.PARENTESI_CHIUSA);
                    break;
                case '+':
                    tokensList.add(Operatore.ADD);
                    break;
                case '-':
                    tokensList.add(Operatore.SUB);
                    break;
                case '*':
                    tokensList.add(Operatore.MULT);
                    break;
                case '/':
                    tokensList.add(Operatore.DIV);
                    break;
                case '^':
                    tokensList.add(Operatore.POW);
                    break;
                case '0', '1', '2', '3', '4', '5', '6', '7', '8', '9':
                    inLetturaNumero = true;

                default:
                    throw new ExpressionException("Syntax Error");


            }
        }
    }
    public boolean controlloParentesi() {
        int n = 0;
        for (Object o : tokensList) {
            if (o == Parentesi.PARENTESI_APERTA) {
                n++;
            } else if (o == Parentesi.PARENTESI_CHIUSA) {
                n--;
            }
            if (n < 0) return false;
        }
        return n == 0;
    }
    private void shuntingYard() throws ExpressionException {


        for (Object token : tokensList) {
            if (token instanceof Frazione) {
                output.push(token);
            } else if (token instanceof Operatore) {
                Operatore o1 = (Operatore) token;

                while (!operatori.isEmpty() && operatori.peek() instanceof Operatore) {
                    Operatore o2 = (Operatore) operatori.peek();
                    if (o2.getPriority() >= o1.getPriority()) {
                        output.push(operatori.pop());
                    } else {
                        break;
                    }
                }
                operatori.push(o1);
            } else if (token == Parentesi.PARENTESI_APERTA) {
                operatori.push(token);
            } else if (token == Parentesi.PARENTESI_CHIUSA) {

                while (!operatori.isEmpty() && operatori.peek() != Parentesi.PARENTESI_APERTA) {
                    output.push(operatori.pop());
                }
                operatori.pop();
            }
        }


        while (!operatori.isEmpty()) {

            output.push(operatori.pop());
        }


    }
    public void risolvi(){
        Stack<Object> output = new Stack<>();
        for (Object o : rpn){
            if(o instanceof Frazione){
                output.push((Frazione)o);
            }else{
                Frazione n2 = (Frazione) output.pop();
                switch (Operatore o){
                    case Add
                }        }
        }
        Frazione risultato = (Frazione)output.pop();
        return risultato;
    }

}

