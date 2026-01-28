package levi.calcolatrice.model;

import java.util.ArrayList;
import java.util.Stack;

public class Espressione {
    private String inputExpr;
    ArrayList tokensList;
    private ArrayList<Object> rpn;
    Stack<Frazione> output = new Stack<>();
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
                output.push((Frazione) token);
            } else if (token instanceof Operatore) {
                Operatore o1 = (Operatore) token;

                while (!operatori.isEmpty() && operatori.peek() instanceof Operatore) {
                    Operatore o2 = (Operatore) operatori.peek();
                    if (o2.getPriority() >= o1.getPriority()) {
                        output.push((Frazione) operatori.pop());
                    } else {
                        break;
                    }
                }
                operatori.push(o1);
            } else if (token == Parentesi.PARENTESI_APERTA) {
                operatori.push(token);
            } else if (token == Parentesi.PARENTESI_CHIUSA) {

                while (!operatori.isEmpty() && operatori.peek() != Parentesi.PARENTESI_APERTA) {
                    output.push((Frazione) operatori.pop());
                }
                if (!operatori.isEmpty() && operatori.peek() == Parentesi.PARENTESI_APERTA) {
                    output.push((Frazione) operatori.pop());
                }else {
                    throw new ExpressionException("Parentesi non bilanciate");
                }
            }else {
                throw new ExpressionException("Token scounusciuto: " + token);
            }
        }


        while (!operatori.isEmpty()) {
            Object top = operatori.pop();
            if (top == Parentesi.PARENTESI_APERTA || top == Parentesi.PARENTESI_CHIUSA){
                throw new ExpressionException("Parentesi non bilanciate");
            }

            output.push((Frazione) operatori.pop());
        }
    }

    public Frazione risolvi(){
        Stack<Frazione> stack = new Stack<>();
        for (Object o : output){
            if(o instanceof Frazione){
                stack.push((Frazione)o);
            }else if(o instanceof Operatore){
                Operatore op = (Operatore) o;

                Frazione n1 = output.pop();
                Frazione n2 = output.pop();

                switch ((Operatore)o){
                    case ADD -> stack.push(n1.add(n2));
                    case SUB -> stack.push(n1.sott(n2));
                    case MULT -> stack.push(n1.mult(n2));
                    case DIV -> stack.push(n1.div(n2));
                    case POW -> stack.push(n1.pow(n2));
                    default -> throw new IllegalArgumentException("Operatore sconusciuto" + op);
                }
        }else {
            throw new IllegalArgumentException();
            }
        }
        if (stack.size() != 1){
            throw new IllegalStateException("Espressione non valida, stack finale con " + stack.size() + " elementi");
        }

        return stack.pop();
    }

}

