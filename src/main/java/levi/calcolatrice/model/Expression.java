package levi.calcolatrice.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;

public class Expression {

    private String inputExpr;
    private ArrayList tokenList;
    private ArrayList validTokensList;
    private ArrayList rpnExpression;
    private Frazione risultato;

    public Expression(String inputExpr) {
        this.inputExpr = inputExpr;
        tokenList = new ArrayList();
        validTokensList = new ArrayList();
        rpnExpression = new ArrayList();
    }

    public Frazione getRisultato() {
        return risultato;
    }


    public void scanner() throws ExpressionException {
        long numeratore = 0;
        boolean inLetturaNumero = false;
        int parentesi = 0;
        int pos = 0;

        for (char c : inputExpr.toCharArray()) {
            switch (c) {
                case '+', '-', '*', '/', '^':
                    if (inLetturaNumero) {
                        tokenList.add(new Frazione(numeratore, 1));
                        inLetturaNumero = false;
                    }
                    tokenList.add(Operatore.getOperatore(c));
                    break;

                case '(':
                    if (inLetturaNumero) {
                        tokenList.add(new Frazione(numeratore, 1));
                        inLetturaNumero = false;
                    }
                    tokenList.add(Parentesi.PARENTESI_APERTA);
                    parentesi++;
                    break;

                case ')':
                    if (inLetturaNumero) {
                        tokenList.add(new Frazione(numeratore, 1));
                        inLetturaNumero = false;
                    }
                    tokenList.add(Parentesi.PARENTESI_CHIUSA);
                    parentesi--;
                    if (parentesi < 0)
                        throw new ExpressionException("Parentesi non bilanciate"
                        );
                    break;

                case '0','1','2','3','4','5','6','7','8','9':
                    int digit = c - '0';
                    if (inLetturaNumero)
                        numeratore = numeratore * 10 + digit;
                    else {
                        numeratore = digit;
                        inLetturaNumero = true;
                    }
                    break;

                case ' ':
                    break;

                default:
                    throw new ExpressionException("Carattere non valido"
                    );
            }
            pos++;
        }

        if (inLetturaNumero)
            tokenList.add(new Frazione(numeratore, 1));

        if (parentesi != 0)
            throw new ExpressionException("Parentesi non bilanciate");
    }


    public void parser() throws ExpressionException {
        int stato = 0;
        boolean lastWasOperator = true;

        for (Object token : tokenList) {

            switch (stato) {

                case 0:
                    if (token instanceof Frazione) {
                        validTokensList.add(token);
                        stato = 2;
                        lastWasOperator = false;
                    }
                    else if (token == Parentesi.PARENTESI_APERTA) {
                        validTokensList.add(token);
                        lastWasOperator = true;
                    }
                    else if (token instanceof Operatore op) {
                        if (op == Operatore.SUB && lastWasOperator) {
                            validTokensList.add(new Frazione(-1,1));
                            validTokensList.add(Operatore.MULT);
                            lastWasOperator = true;
                            break;
                        }
                        throw new ExpressionException("Operatore inatteso");
                    }
                    break;

                case 1:
                    if (token instanceof Frazione) {
                        validTokensList.add(token);
                        stato = 2;
                        lastWasOperator = false;
                    }
                    else if (token == Parentesi.PARENTESI_APERTA) {
                        validTokensList.add(token);
                        stato = 0;
                        lastWasOperator = true;
                    }
                    else if (token instanceof Operatore op) {
                        if (op == Operatore.SUB) {
                            validTokensList.add(new Frazione(-1,1));
                            validTokensList.add(Operatore.MULT);
                            lastWasOperator = true;
                            break;
                        }
                        throw new ExpressionException("Doppio operatore");
                    }
                    break;

                case 2:
                    if (token instanceof Operatore) {
                        validTokensList.add(token);
                        stato = 1;
                        lastWasOperator = true;
                    }
                    else if (token == Parentesi.PARENTESI_CHIUSA) {
                        validTokensList.add(token);
                        lastWasOperator = false;
                    }
                    else if (token == Parentesi.PARENTESI_APERTA) {
                        throw new ExpressionException("Parentesi aperta dopo numero");
                    }
                    else {
                        throw new ExpressionException("Token inatteso");
                    }
                    break;
            }
        }

        if (stato == 1)
            throw new ExpressionException("Espressione incompleta");
    }




    public void toRPN() throws ExpressionException{
        Deque<Object> stack = new ArrayDeque<>();

        for(Object token : validTokensList){

            if(token instanceof Frazione){
                rpnExpression.add(token);

            } else if (token instanceof Operatore op1) {

                while (!stack.isEmpty() && stack.peek() instanceof Operatore op2) {
                    boolean cond1 = op1.isLeftAssociative() && op1.getPriority() <= op2.getPriority();
                    boolean cond2 = !op1.isLeftAssociative() && op1.getPriority() < op2.getPriority();

                    if(cond1 || cond2){
                        rpnExpression.add(stack.pop());
                    }else{
                        break;
                    }
                }
                stack.push(op1);

            } else if (token == Parentesi.PARENTESI_APERTA) {
                stack.push(token);

            } else if (token == Parentesi.PARENTESI_CHIUSA) {
                boolean foundOpen = false;

                while(!stack.isEmpty()){
                    Object top = stack.pop();

                    if(top == Parentesi.PARENTESI_APERTA){
                        foundOpen = true;
                        break;
                    }
                    rpnExpression.add(top);
                }
                if(!foundOpen){
                    throw new ExpressionException("Parentesi non bilanciate");
                }
            }
        }


        while (!stack.isEmpty()){
            Object top = stack.pop();

            if(top instanceof Parentesi)
                throw new ExpressionException("Parentesi non bilanciate");

            rpnExpression.add(top);
        }
    }



    public void calcRPN() {
        Deque<Frazione> stack = new ArrayDeque<>();

        for (Object token : rpnExpression) {
            if (token instanceof Frazione f) {
                stack.push(f);
            } else {
                Frazione b = stack.pop();
                Frazione a = stack.pop();
                Frazione r = null;

                switch ((Operatore) token) {
                    case ADD -> r = a.sum(b);
                    case SUB -> r = a.sub(b);
                    case MULT -> r = a.mult(b);
                    case DIV -> r = a.div(b);
                    case POW -> r = a.pow(b);
                }
                stack.push(r);
            }
        }

        risultato = stack.pop();
    }
}