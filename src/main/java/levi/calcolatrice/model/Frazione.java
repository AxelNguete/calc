package levi.calcolatrice.model;

public class Frazione {
    long numeratore;
    long denominatore;

    public Frazione(long numeratore, long denominatore) {
        if (denominatore == 0)
            throw new ArithmeticException("Non definito razionale con denominatore = 0");

        this.numeratore = numeratore;
        this.denominatore = denominatore;
        normalizza();
    }

    private void normalizza() {
        // in caso sia 0
        if (numeratore == 0) {
            denominatore = 1;
            return;
        }
        // segni
        if (denominatore < 0) {
            denominatore *= -1;
            numeratore *= -1;
        }
        // semplificazione
        long mcd = massimoComunDenominatore(numeratore, denominatore);
        numeratore /= mcd;
        denominatore /= mcd;
    }

    private static long massimoComunDenominatore(long a, long b) {
        long a1 = Math.abs(a);
        long b1 = Math.abs(b);
        while (a1 != b1) {
            if (a1 > b1) {
                a1 -= b1;
            }else if (b1 > a1) {
                b1 -= a1;
                }
        }
        return a1;
    }

    @Override
    public String toString() {
        if (numeratore == 0) return "0";
        if (denominatore == 1) return Long.toString(numeratore);
        return numeratore + "/" + denominatore;
    }

    public Frazione mult(Frazione f) {
        return new Frazione(numeratore * f.numeratore, denominatore * f.denominatore);
    }

    private Frazione inverso() {
        return new Frazione(denominatore, numeratore);
    }

    public Frazione div(Frazione f) {
        return mult(f.inverso());
    }

    public Frazione sum(Frazione f) {
        long mcm = (denominatore * f.denominatore) /
                massimoComunDenominatore(denominatore, f.denominatore);
        long num = numeratore * (mcm / denominatore)
                + f.numeratore * (mcm / f.denominatore);
        return new Frazione(num, mcm);
    }

    public Frazione sub(Frazione f) {
        return sum(new Frazione(-f.numeratore, f.denominatore));
    }

    public Frazione pow(Frazione exp) {
        if (exp.denominatore != 1)
            throw new ArithmeticException("Esponente non intero non supportato");

        long e = exp.numeratore;

        if (e == 0) {
            if (numeratore == 0)
                throw new ArithmeticException("0^0 non definito");
            return new Frazione(1, 1);
        }

        if (e > 0)
            return new Frazione(
                    (long) Math.pow(numeratore, e),
                    (long) Math.pow(denominatore, e)
            );
        else
            return new Frazione(
                    (long) Math.pow(denominatore, -e),
                    (long) Math.pow(numeratore, -e)
            );
    }
}
