package levi.calcolatrice.model;

public enum Operatore {
    ADD('+', 1, true),
    SUB('-', 1, true),
    MULT('*', 2, true),
    DIV('/', 2, true),
    POW('^', 3, false);

    private char simbolo;
    private int priority;
    private boolean leftAssociative;

    Operatore(char simbolo, int priority, boolean leftAssociative) {
        this.simbolo = simbolo;
        this.priority = priority;
        this.leftAssociative = leftAssociative;
    }

    public char getSimbolo() {
        return simbolo;
    }

    public int getPriority() {
        return priority;
    }

    public boolean isLeftAssociative() {
        return leftAssociative;
    }

    public static Operatore getOperatore(char simbolo) {
        for (Operatore op : values())
            if (op.simbolo == simbolo)
                return op;
        return null;
    }
}
