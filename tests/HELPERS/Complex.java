public class Complex {
    public final double re;
    public final double im;

    public Complex(double re, double im) {
        this.re = re;
        this.im = im;
    }

    public Complex add(Complex other) {
        return new Complex(
            re + other.re,
            im + other.im
        );
    }

    public Complex subtract(Complex other) {
        return new Complex(
            re - other.re,
            im - other.im
        );
    }

    public Complex multiply(Complex other) {
        return new Complex(
            re * other.re - im * other.im,
            re * other.im + im * other.re
        );
    }

    public Complex multiply(double value) {
        return new Complex(re * value, im * value);
    }

    public Complex divide(Complex other) {
        double denom = other.re * other.re
                    + other.im * other.im;

        return new Complex(
            (re * other.re + im * other.im) / denom,
            (im * other.re - re * other.im) / denom
        );
    }

    public double abs() {
        return Math.hypot(re, im);
    }

    public Complex pow(Complex exponent) {
        // z^w = exp(w * log(z))
        double r = abs();
        double theta = Math.atan2(im, re);

        double logRe = Math.log(r);
        double logIm = theta;

        double resultRe =
            exponent.re * logRe - exponent.im * logIm;

        double resultIm =
            exponent.re * logIm + exponent.im * logRe;

        double magnitude = Math.exp(resultRe);

        return new Complex(
            magnitude * Math.cos(resultIm),
            magnitude * Math.sin(resultIm)
        );
    }

    public Complex pow(double exponent) {
        return pow(new Complex(exponent, 0.0));
    }

    @Override
    public String toString() {
        if (im >= 0.0)
            return re + " + " + im + "i";

        return re + " - " + (-im) + "i";
    }
}

