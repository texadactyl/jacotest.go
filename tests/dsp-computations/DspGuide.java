import java.io.PrintStream;
import java.util.Arrays;
import java.util.Random;

/**
 * Java 21 conversion of the BASIC (and one Fortran) programs from
 * "The Scientist and Engineer's Guide to Digital Signal Processing"
 * (www.dspguide.com), originally for noncommercial use.
 *
 * Conversion notes:
 *  - Signals are 1024 points (not 512); spectra are therefore 513 points (0 to N/2).
 *  - "Mythical" load/store subroutines (GOSUB XXXX) became method parameters and return values.
 *  - Java arrays are sized by element count; BASIC DIM X[511] meant 512 elements.
 *  - PI is Math.PI rather than the truncated 3.14159265.
 *  - Original listing errata are corrected; each is marked "ERRATUM" below.
 */
public final class DspGuide {

    /** Number of points in a time domain signal (was 512 in the original text). */
    public static final int SIGNAL_LENGTH = 1024;

    /** Number of points in the positive-frequency half of its spectrum: 0 to N/2. */
    public static final int SPECTRUM_LENGTH = SIGNAL_LENGTH / 2 + 1;

    private DspGuide() {
    }

    // ------------------------------------------------------------------
    // Result types
    // ------------------------------------------------------------------

    public record Statistics(double mean, double standardDeviation) {
    }

    public record HistogramStatistics(int[] histogram, double mean, double standardDeviation) {
    }

    /** Frequency domain in rectangular form: real and imaginary parts. */
    public record Spectrum(double[] real, double[] imaginary) {
    }

    /** Frequency domain in polar form. */
    public record PolarSpectrum(double[] magnitude, double[] phase) {
    }

    /** Recursion coefficients of one pole-pair stage. */
    public record StageCoefficients(double a0, double a1, double a2, double b1, double b2) {
    }

    /** Recursion coefficients of a complete recursive filter. */
    public record RecursionCoefficients(double[] aCoefficients, double[] bCoefficients) {
    }

    public record IterativeFilterDesign(double[] aCoefficients, double[] bCoefficients, double finalError) {
    }

    public record NeuralWeights(double[][] hiddenWeights, double[] outputWeights) {
    }

    // ------------------------------------------------------------------
    // Chapter 2: Statistics
    // ------------------------------------------------------------------

    /** Table 2-1: mean and standard deviation (Eq. 2-1 and 2-2). */
    public static Statistics meanAndStandardDeviation(double[] signal) {
        int numPoints = signal.length;
        System.out.printf("meanAndStandardDeviation: numPoints: %d, signal: %s\n", numPoints, ArrayHelpers.dToString(signal, 10));

        double mean = 0;
        for (int sampleIndex = 0; sampleIndex < numPoints; sampleIndex++) {
            mean += signal[sampleIndex];
        }
        mean /= numPoints;

        double variance = 0;
        for (int sampleIndex = 0; sampleIndex < numPoints; sampleIndex++) {
            double deviation = signal[sampleIndex] - mean;
            variance += deviation * deviation;
        }
        variance /= (numPoints - 1);

        return new Statistics(mean, Math.sqrt(variance));
    }

    /**
     * Table 2-2: running statistics (Eq. 2-3). Element k of the result holds the mean and
     * standard deviation of samples 0 through k. Element 0 is NaN for the standard deviation
     * because a single sample has no sample variance (division by zero, as in the original).
     */
    public static Statistics[] runningStatistics(double[] signal) {
        Statistics[] result = new Statistics[signal.length];
        int numPoints = 0;
        double sum = 0;
        double sumSquares = 0;

        for (int sampleIndex = 0; sampleIndex < signal.length; sampleIndex++) {
            numPoints++;
            sum += signal[sampleIndex];
            sumSquares += signal[sampleIndex] * signal[sampleIndex];

            double mean = sum / numPoints;
            double variance = (sumSquares - sum * sum / numPoints) / (numPoints - 1);
            result[sampleIndex] = new Statistics(mean, Math.sqrt(variance));
        }
        return result;
    }

    /** Table 2-3: histogram, mean and standard deviation of a signal of integers 0 to 255. */
    public static HistogramStatistics histogramStatistics(int[] signal) {
        int numPoints = signal.length;
        int[] histogram = new int[256];

        for (int sampleIndex = 0; sampleIndex < numPoints; sampleIndex++) {
            histogram[signal[sampleIndex]]++;
        }

        double mean = 0;
        for (int level = 0; level < 256; level++) {
            mean += level * histogram[level];
        }
        mean /= numPoints;

        double variance = 0;
        for (int level = 0; level < 256; level++) {
            double deviation = level - mean;
            // ERRATUM: original read H[I%] (an undeclared array) instead of H%[I%].
            variance += histogram[level] * deviation * deviation;
        }
        variance /= (numPoints - 1);

        return new HistogramStatistics(histogram, mean, Math.sqrt(variance));
    }

    /**
     * Table 2-4: binned histogram of a floating point signal in the range 0.0 to 10.0,
     * using 1000 bins.
     */
    public static int[] binnedHistogram(double[] signal) {
        final int numBins = 1000;
        final double maxSignalValue = 10.0;
        int[] histogram = new int[numBins];

        for (int sampleIndex = 0; sampleIndex < signal.length; sampleIndex++) {
            // ERRATUM: original multiplied by .01; 1000 bins over 0 to 10 needs a factor of 100.
            int binNumber = (int) (signal[sampleIndex] * (numBins / maxSignalValue));
            if (binNumber >= numBins) {
                binNumber = numBins - 1; // a sample exactly equal to 10.0 belongs in the top bin
            }
            histogram[binNumber]++;
        }
        return histogram;
    }

    // ------------------------------------------------------------------
    // Chapter 6: Convolution
    // ------------------------------------------------------------------

    /** Table 6-1: convolution using the input side algorithm. */
    public static double[] convolveInputSide(double[] inputSignal, double[] impulseResponse) {
        double[] outputSignal = new double[inputSignal.length + impulseResponse.length - 1];

        for (int inputIndex = 0; inputIndex < inputSignal.length; inputIndex++) {
            for (int kernelIndex = 0; kernelIndex < impulseResponse.length; kernelIndex++) {
                outputSignal[inputIndex + kernelIndex] +=
                        inputSignal[inputIndex] * impulseResponse[kernelIndex];
            }
        }
        return outputSignal;
    }

    /** Table 6-2: convolution using the output side algorithm. */
    public static double[] convolveOutputSide(double[] inputSignal, double[] impulseResponse) {
        double[] outputSignal = new double[inputSignal.length + impulseResponse.length - 1];

        for (int outputIndex = 0; outputIndex < outputSignal.length; outputIndex++) {
            double accumulator = 0;
            for (int kernelIndex = 0; kernelIndex < impulseResponse.length; kernelIndex++) {
                int inputIndex = outputIndex - kernelIndex;
                if (inputIndex < 0 || inputIndex >= inputSignal.length) {
                    continue;
                }
                accumulator += impulseResponse[kernelIndex] * inputSignal[inputIndex];
            }
            outputSignal[outputIndex] = accumulator;
        }
        return outputSignal;
    }

    // ------------------------------------------------------------------
    // Chapter 8: The Discrete Fourier Transform
    // ------------------------------------------------------------------

    /** Cosine amplitudes (element 0) and sine amplitudes (element 1) from Eq. 8-3. */
    private static double[][] waveAmplitudes(Spectrum spectrum, int numPoints) {
        int numFrequencies = numPoints / 2 + 1;
        double[] cosineAmplitude = new double[numFrequencies];
        double[] sineAmplitude = new double[numFrequencies];

        for (int freqIndex = 0; freqIndex < numFrequencies; freqIndex++) {
            cosineAmplitude[freqIndex] = spectrum.real()[freqIndex] / (numPoints / 2.0);
            sineAmplitude[freqIndex] = -spectrum.imaginary()[freqIndex] / (numPoints / 2.0);
        }
        cosineAmplitude[0] = cosineAmplitude[0] / 2;
        cosineAmplitude[numPoints / 2] = cosineAmplitude[numPoints / 2] / 2;

        return new double[][] {cosineAmplitude, sineAmplitude};
    }

    /**
     * Table 8-1, synthesis method #1 (Eq. 8-2): loop through each frequency, generating the
     * entire length of its cosine and sine waves, and add them to the accumulator signal.
     * The spectrum has numPoints/2+1 points; the result has numPoints points.
     */
    public static double[] inverseDftByFrequency(Spectrum spectrum, int numPoints) {
        double[][] amplitudes = waveAmplitudes(spectrum, numPoints);
        double[] timeDomain = new double[numPoints];

        for (int freqIndex = 0; freqIndex <= numPoints / 2; freqIndex++) {
            for (int sampleIndex = 0; sampleIndex < numPoints; sampleIndex++) {
                double angle = 2 * Math.PI * freqIndex * sampleIndex / numPoints;
                timeDomain[sampleIndex] += amplitudes[0][freqIndex] * Math.cos(angle);
                timeDomain[sampleIndex] += amplitudes[1][freqIndex] * Math.sin(angle);
            }
        }
        return timeDomain;
    }

    /**
     * Table 8-1, synthesis method #2 (Eq. 8-2): loop through each sample in the time domain
     * and sum the corresponding samples from each cosine and sine wave.
     */
    public static double[] inverseDftBySample(Spectrum spectrum, int numPoints) {
        double[][] amplitudes = waveAmplitudes(spectrum, numPoints);
        double[] timeDomain = new double[numPoints];

        for (int sampleIndex = 0; sampleIndex < numPoints; sampleIndex++) {
            for (int freqIndex = 0; freqIndex <= numPoints / 2; freqIndex++) {
                double angle = 2 * Math.PI * freqIndex * sampleIndex / numPoints;
                timeDomain[sampleIndex] += amplitudes[0][freqIndex] * Math.cos(angle);
                timeDomain[sampleIndex] += amplitudes[1][freqIndex] * Math.sin(angle);
            }
        }
        return timeDomain;
    }

    /** Table 8-2: the discrete Fourier transform by correlation (Eq. 8-4). */
    public static Spectrum dft(double[] timeDomain) {
        int numPoints = timeDomain.length;
        int numFrequencies = numPoints / 2 + 1;
        double[] real = new double[numFrequencies];
        double[] imaginary = new double[numFrequencies];

        for (int freqIndex = 0; freqIndex < numFrequencies; freqIndex++) {
            for (int sampleIndex = 0; sampleIndex < numPoints; sampleIndex++) {
                double angle = 2 * Math.PI * freqIndex * sampleIndex / numPoints;
                // ERRATUM: original read X[I%] although the signal was declared XX[ ].
                real[freqIndex] += timeDomain[sampleIndex] * Math.cos(angle);
                imaginary[freqIndex] -= timeDomain[sampleIndex] * Math.sin(angle);
            }
        }
        return new Spectrum(real, imaginary);
    }

    /** Table 8-3, first half: rectangular-to-polar conversion (Eq. 8-6). */
    public static PolarSpectrum rectangularToPolar(Spectrum spectrum) {
        int numFrequencies = spectrum.real().length;
        double[] magnitude = new double[numFrequencies];
        double[] phase = new double[numFrequencies];

        for (int freqIndex = 0; freqIndex < numFrequencies; freqIndex++) {
            double realPart = spectrum.real()[freqIndex];
            double imaginaryPart = spectrum.imaginary()[freqIndex];

            magnitude[freqIndex] = Math.sqrt(realPart * realPart + imaginaryPart * imaginaryPart);
            if (realPart == 0) {
                realPart = 1E-20; // prevent divide by 0
            }
            phase[freqIndex] = Math.atan(imaginaryPart / realPart);

            // correct the arctangent
            if (realPart < 0 && imaginaryPart < 0) {
                phase[freqIndex] = phase[freqIndex] - Math.PI;
            }
            if (realPart < 0 && imaginaryPart >= 0) {
                phase[freqIndex] = phase[freqIndex] + Math.PI;
            }
        }
        return new PolarSpectrum(magnitude, phase);
    }

    /** Table 8-3, second half: polar-to-rectangular conversion (Eq. 8-7). */
    public static Spectrum polarToRectangular(PolarSpectrum polar) {
        int numFrequencies = polar.magnitude().length;
        double[] real = new double[numFrequencies];
        double[] imaginary = new double[numFrequencies];

        for (int freqIndex = 0; freqIndex < numFrequencies; freqIndex++) {
            real[freqIndex] = polar.magnitude()[freqIndex] * Math.cos(polar.phase()[freqIndex]);
            imaginary[freqIndex] = polar.magnitude()[freqIndex] * Math.sin(polar.phase()[freqIndex]);
        }
        return new Spectrum(real, imaginary);
    }

    /** Table 8-4: phase unwrapping. The first point of all phase signals is zero. */
    public static double[] unwrapPhase(double[] phase) {
        double[] unwrappedPhase = new double[phase.length];
        unwrappedPhase[0] = 0;

        for (int freqIndex = 1; freqIndex < phase.length; freqIndex++) {
            long correction = Math.round((unwrappedPhase[freqIndex - 1] - phase[freqIndex]) / (2 * Math.PI));
            unwrappedPhase[freqIndex] = phase[freqIndex] + correction * 2 * Math.PI;
        }
        return unwrappedPhase;
    }

    // ------------------------------------------------------------------
    // Chapter 12: The Fast Fourier Transform
    // ------------------------------------------------------------------

    /**
     * Table 12-1: negative frequency generation. On entry, real[] and imaginary[] hold the
     * frequency domain in samples 0 to numPoints/2; on return they hold samples 0 to numPoints-1.
     */
    public static void negativeFrequencyGeneration(double[] real, double[] imaginary, int numPoints) {
        for (int freqIndex = numPoints / 2 + 1; freqIndex <= numPoints - 1; freqIndex++) {
            real[freqIndex] = real[numPoints - freqIndex];
            imaginary[freqIndex] = -imaginary[numPoints - freqIndex];
        }
    }

    /** Table 12-2: complex DFT by correlation. All signals run from 0 to numPoints-1. */
    public static Spectrum complexDftByCorrelation(double[] timeReal, double[] timeImaginary) {
        int numPoints = timeReal.length;
        double[] real = new double[numPoints];
        double[] imaginary = new double[numPoints];

        for (int freqIndex = 0; freqIndex < numPoints; freqIndex++) {
            for (int sampleIndex = 0; sampleIndex < numPoints; sampleIndex++) {
                double angle = 2 * Math.PI * freqIndex * sampleIndex / numPoints;
                double sinusoidReal = Math.cos(angle);
                double sinusoidImaginary = -Math.sin(angle);
                real[freqIndex] += timeReal[sampleIndex] * sinusoidReal
                        - timeImaginary[sampleIndex] * sinusoidImaginary;
                imaginary[freqIndex] += timeReal[sampleIndex] * sinusoidImaginary
                        + timeImaginary[sampleIndex] * sinusoidReal;
            }
        }
        return new Spectrum(real, imaginary);
    }

    /**
     * Table 12-3: the original Fortran FFT subroutine, converted. The Fortran arrays are
     * 1-based; real[] and imaginary[] here are 0-based, so Fortran X(n) is element n-1.
     * The transform is done in place. numPoints = 2 to the power log2Points.
     */
    public static void fftFortranStyle(double[] real, double[] imaginary, int log2Points) {
        int numPoints = 1 << log2Points;

        for (int stage = 1; stage <= log2Points; stage++) {
            int butterflySpan = 1 << (log2Points + 1 - stage);
            int halfSpan = butterflySpan / 2;
            double twiddleReal = 1.0;
            double twiddleImaginary = 0.0;
            double stepReal = Math.cos(Math.PI / halfSpan);
            double stepImaginary = -Math.sin(Math.PI / halfSpan);

            for (int group = 1; group <= halfSpan; group++) {
                for (int top = group; top <= numPoints; top += butterflySpan) {
                    int bottom = top + halfSpan;
                    double sumReal = real[top - 1] + real[bottom - 1];
                    double sumImaginary = imaginary[top - 1] + imaginary[bottom - 1];
                    double differenceReal = real[top - 1] - real[bottom - 1];
                    double differenceImaginary = imaginary[top - 1] - imaginary[bottom - 1];

                    real[bottom - 1] = differenceReal * twiddleReal - differenceImaginary * twiddleImaginary;
                    imaginary[bottom - 1] = differenceReal * twiddleImaginary + differenceImaginary * twiddleReal;
                    real[top - 1] = sumReal;
                    imaginary[top - 1] = sumImaginary;
                }
                double previousTwiddleReal = twiddleReal;
                twiddleReal = previousTwiddleReal * stepReal - twiddleImaginary * stepImaginary;
                twiddleImaginary = previousTwiddleReal * stepImaginary + twiddleImaginary * stepReal;
            }
        }

        // Bit reversal sorting
        int halfPoints = numPoints / 2;
        int lastIndex = numPoints - 1;
        int target = 1;
        for (int source = 1; source <= lastIndex; source++) {
            if (source < target) {
                swapSamples(real, imaginary, source - 1, target - 1);
            }
            int carry = halfPoints;
            while (carry < target) {
                target = target - carry;
                carry = carry / 2;
            }
            target = target + carry;
        }
    }

    /**
     * Table 12-4: the fast Fourier transform, in place, on the first numPoints samples of
     * real[] and imaginary[]. numPoints must be a power of two.
     */
    public static void fft(double[] real, double[] imaginary, int numPoints) {
        int lastIndex = numPoints - 1;
        int halfPoints = numPoints / 2;
        int numStages = (int) Math.round(Math.log(numPoints) / Math.log(2));

        // Bit reversal sorting
        int target = halfPoints;
        for (int source = 1; source <= numPoints - 2; source++) {
            if (source < target) {
                swapSamples(real, imaginary, source, target);
            }
            int carry = halfPoints;
            while (carry <= target) {
                target = target - carry;
                carry = carry / 2;
            }
            target = target + carry;
        }

        // Loop for each stage
        for (int stage = 1; stage <= numStages; stage++) {
            int butterflySpan = 1 << stage;
            int halfSpan = butterflySpan / 2;
            double twiddleReal = 1;
            double twiddleImaginary = 0;
            double stepReal = Math.cos(Math.PI / halfSpan);
            double stepImaginary = -Math.sin(Math.PI / halfSpan);

            // Loop for each sub DFT
            for (int group = 1; group <= halfSpan; group++) {
                int groupStart = group - 1;

                // Loop for each butterfly
                for (int top = groupStart; top <= lastIndex; top += butterflySpan) {
                    int bottom = top + halfSpan;
                    double tempReal = real[bottom] * twiddleReal - imaginary[bottom] * twiddleImaginary;
                    double tempImaginary = real[bottom] * twiddleImaginary + imaginary[bottom] * twiddleReal;
                    real[bottom] = real[top] - tempReal;
                    imaginary[bottom] = imaginary[top] - tempImaginary;
                    real[top] = real[top] + tempReal;
                    imaginary[top] = imaginary[top] + tempImaginary;
                }
                double previousTwiddleReal = twiddleReal;
                twiddleReal = previousTwiddleReal * stepReal - twiddleImaginary * stepImaginary;
                twiddleImaginary = previousTwiddleReal * stepImaginary + twiddleImaginary * stepReal;
            }
        }
    }

    private static void swapSamples(double[] real, double[] imaginary, int firstIndex, int secondIndex) {
        double tempReal = real[secondIndex];
        double tempImaginary = imaginary[secondIndex];
        real[secondIndex] = real[firstIndex];
        imaginary[secondIndex] = imaginary[firstIndex];
        real[firstIndex] = tempReal;
        imaginary[firstIndex] = tempImaginary;
    }

    /**
     * Table 12-5: inverse FFT. On entry, real[] and imaginary[] hold the complex frequency
     * domain; on return they hold the complex time domain (in place).
     */
    public static void inverseFft(double[] real, double[] imaginary, int numPoints) {
        for (int freqIndex = 0; freqIndex < numPoints; freqIndex++) {
            imaginary[freqIndex] = -imaginary[freqIndex];
        }

        fft(real, imaginary, numPoints);

        for (int sampleIndex = 0; sampleIndex < numPoints; sampleIndex++) {
            real[sampleIndex] = real[sampleIndex] / numPoints;
            imaginary[sampleIndex] = -imaginary[sampleIndex] / numPoints;
        }
    }

    /**
     * Table 12-6: inverse FFT for real signals. On entry, real[] and imaginary[] hold the
     * frequency domain in samples 0 to numPoints/2 (the rest are ignored and overwritten).
     * On return, real[] holds the real time domain and imaginary[] holds zeros.
     */
    public static void inverseFftForRealSignals(double[] real, double[] imaginary, int numPoints) {
        // Make the frequency domain symmetrical (as in Table 12-1)
        negativeFrequencyGeneration(real, imaginary, numPoints);

        // Add real and imaginary parts together
        for (int freqIndex = 0; freqIndex < numPoints; freqIndex++) {
            real[freqIndex] = real[freqIndex] + imaginary[freqIndex];
        }

        // ERRATUM: the original comment said "Table 12-6"; this is the FFT for real signals, Table 12-7.
        fftForRealSignals(real, imaginary, numPoints);

        // Add real and imaginary parts together and divide the time domain by numPoints
        for (int sampleIndex = 0; sampleIndex < numPoints; sampleIndex++) {
            real[sampleIndex] = (real[sampleIndex] + imaginary[sampleIndex]) / numPoints;
            imaginary[sampleIndex] = 0;
        }
    }

    /**
     * Table 12-7: FFT for real signals. On entry, real[] holds the real input signal and the
     * values in imaginary[] are ignored. On return, real[] and imaginary[] hold the DFT output
     * for samples 0 to numPoints-1.
     */
    public static void fftForRealSignals(double[] real, double[] imaginary, int numPoints) {
        // Separate even and odd points
        int halfLast = numPoints / 2 - 1;
        for (int pairIndex = 0; pairIndex <= halfLast; pairIndex++) {
            real[pairIndex] = real[2 * pairIndex];
            imaginary[pairIndex] = real[2 * pairIndex + 1];
        }

        // Calculate the numPoints/2 point FFT (Table 12-4)
        fft(real, imaginary, numPoints / 2);

        // Even/odd frequency domain decomposition
        int lastIndex = numPoints - 1;
        int halfPoints = numPoints / 2;
        int quarterLast = numPoints / 4 - 1;
        for (int freqIndex = 1; freqIndex <= quarterLast; freqIndex++) {
            int mirrorIndex = halfPoints - freqIndex;
            int upperIndex = freqIndex + halfPoints;
            int upperMirrorIndex = mirrorIndex + halfPoints;

            real[upperIndex] = (imaginary[freqIndex] + imaginary[mirrorIndex]) / 2;
            real[upperMirrorIndex] = real[upperIndex];
            imaginary[upperIndex] = -(real[freqIndex] - real[mirrorIndex]) / 2;
            imaginary[upperMirrorIndex] = -imaginary[upperIndex];
            real[freqIndex] = (real[freqIndex] + real[mirrorIndex]) / 2;
            real[mirrorIndex] = real[freqIndex];
            imaginary[freqIndex] = (imaginary[freqIndex] - imaginary[mirrorIndex]) / 2;
            imaginary[mirrorIndex] = -imaginary[freqIndex];
        }
        real[numPoints * 3 / 4] = imaginary[numPoints / 4];
        real[halfPoints] = imaginary[0];
        imaginary[numPoints * 3 / 4] = 0;
        imaginary[halfPoints] = 0;
        imaginary[numPoints / 4] = 0;
        imaginary[0] = 0;

        // Complete the last FFT stage
        int numStages = (int) Math.round(Math.log(numPoints) / Math.log(2));
        int butterflySpan = 1 << numStages;
        int halfSpan = butterflySpan / 2;
        double twiddleReal = 1;
        double twiddleImaginary = 0;
        double stepReal = Math.cos(Math.PI / halfSpan);
        double stepImaginary = -Math.sin(Math.PI / halfSpan);

        for (int group = 1; group <= halfSpan; group++) {
            int groupStart = group - 1;
            for (int top = groupStart; top <= lastIndex; top += butterflySpan) {
                int bottom = top + halfSpan;
                double tempReal = real[bottom] * twiddleReal - imaginary[bottom] * twiddleImaginary;
                double tempImaginary = real[bottom] * twiddleImaginary + imaginary[bottom] * twiddleReal;
                real[bottom] = real[top] - tempReal;
                imaginary[bottom] = imaginary[top] - tempImaginary;
                real[top] = real[top] + tempReal;
                imaginary[top] = imaginary[top] + tempImaginary;
            }
            double previousTwiddleReal = twiddleReal;
            twiddleReal = previousTwiddleReal * stepReal - twiddleImaginary * stepImaginary;
            twiddleImaginary = previousTwiddleReal * stepImaginary + twiddleImaginary * stepReal;
        }
    }

    // ------------------------------------------------------------------
    // Chapter 15: Moving average filters
    // ------------------------------------------------------------------

    /**
     * Table 15-1: moving average filter. With filterLength = 101 and 5000 input samples,
     * samples 50 through 4949 of the result are filtered; the rest are zero.
     */
    public static double[] movingAverage(double[] inputSignal, int filterLength) {
        int halfWidth = filterLength / 2;
        double[] outputSignal = new double[inputSignal.length];

        for (int centerIndex = halfWidth; centerIndex <= inputSignal.length - 1 - halfWidth; centerIndex++) {
            double accumulator = 0;
            for (int offset = -halfWidth; offset <= halfWidth; offset++) {
                accumulator += inputSignal[centerIndex + offset];
            }
            outputSignal[centerIndex] = accumulator / filterLength;
        }
        return outputSignal;
    }

    /**
     * Table 15-2: moving average filter implemented by recursion (Eq. 15-3), using a double
     * precision accumulator to prevent round-off drift. Same output layout as movingAverage.
     */
    public static double[] movingAverageByRecursion(double[] inputSignal, int filterLength) {
        int halfWidth = filterLength / 2;
        double[] outputSignal = new double[inputSignal.length];

        // Find the first output sample by averaging the first filterLength points
        double accumulator = 0;
        for (int sampleIndex = 0; sampleIndex < filterLength; sampleIndex++) {
            accumulator += inputSignal[sampleIndex];
        }
        outputSignal[halfWidth] = accumulator / filterLength;

        for (int centerIndex = halfWidth + 1; centerIndex <= inputSignal.length - 1 - halfWidth; centerIndex++) {
            accumulator += inputSignal[centerIndex + halfWidth] - inputSignal[centerIndex - halfWidth - 1];
            // ERRATUM: original stored the raw accumulator; it must be divided by the filter length.
            outputSignal[centerIndex] = accumulator / filterLength;
        }
        return outputSignal;
    }

    // ------------------------------------------------------------------
    // Chapter 16: Windowed-sinc filters
    // ------------------------------------------------------------------

    /**
     * Windowed-sinc low-pass filter kernel of filterOrder+1 points (Eq. 16-4), normalized for
     * unity gain at DC. Hamming window (Table 16-1) or Blackman window (Table 16-2).
     */
    public static double[] windowedSincKernel(double cutoffFrequency, int filterOrder, boolean useBlackmanWindow) {
        double[] kernel = new double[filterOrder + 1];
        double centerIndex = filterOrder / 2.0;

        for (int kernelIndex = 0; kernelIndex <= filterOrder; kernelIndex++) {
            double offset = kernelIndex - centerIndex;
            if (offset == 0) {
                kernel[kernelIndex] = 2 * Math.PI * cutoffFrequency;
            } else {
                kernel[kernelIndex] = Math.sin(2 * Math.PI * cutoffFrequency * offset) / offset;
            }

            double angle = 2 * Math.PI * kernelIndex / filterOrder;
            if (useBlackmanWindow) {
                kernel[kernelIndex] = kernel[kernelIndex] * (0.42 - 0.5 * Math.cos(angle) + 0.08 * Math.cos(2 * angle));
            } else {
                kernel[kernelIndex] = kernel[kernelIndex] * (0.54 - 0.46 * Math.cos(angle));
            }
        }

        // Normalize the low-pass filter kernel for unity gain at DC
        double sum = 0;
        for (int kernelIndex = 0; kernelIndex <= filterOrder; kernelIndex++) {
            sum += kernel[kernelIndex];
        }
        for (int kernelIndex = 0; kernelIndex <= filterOrder; kernelIndex++) {
            kernel[kernelIndex] = kernel[kernelIndex] / sum;
        }
        return kernel;
    }

    /**
     * Table 16-1: low-pass windowed-sinc filter. Convolves the input signal with the kernel;
     * output samples filterOrder through the end are valid, the earlier ones are zero.
     * The original used FC = 0.14 and a 101 point kernel (filterOrder = 100).
     */
    public static double[] lowPassWindowedSinc(double[] inputSignal, double cutoffFrequency, int filterOrder) {
        double[] kernel = windowedSincKernel(cutoffFrequency, filterOrder, false);
        double[] outputSignal = new double[inputSignal.length];

        for (int outputIndex = filterOrder; outputIndex < inputSignal.length; outputIndex++) {
            double accumulator = 0;
            for (int kernelIndex = 0; kernelIndex <= filterOrder; kernelIndex++) {
                accumulator += inputSignal[outputIndex - kernelIndex] * kernel[kernelIndex];
            }
            outputSignal[outputIndex] = accumulator;
        }
        return outputSignal;
    }

    /**
     * Table 16-2: band-pass windowed-sinc filter kernel of filterOrder+1 points. The original
     * used filterOrder = 800, lowerCutoff = 0.196 and upperCutoff = 0.204.
     */
    public static double[] bandPassKernel(double lowerCutoff, double upperCutoff, int filterOrder) {
        int centerIndex = filterOrder / 2;

        // Low-pass kernel for the lower cutoff
        double[] lowPassKernel = windowedSincKernel(lowerCutoff, filterOrder, true);

        // Low-pass kernel for the upper cutoff, turned into a high-pass kernel by spectral inversion
        double[] highPassKernel = windowedSincKernel(upperCutoff, filterOrder, true);
        for (int kernelIndex = 0; kernelIndex <= filterOrder; kernelIndex++) {
            highPassKernel[kernelIndex] = -highPassKernel[kernelIndex];
        }
        highPassKernel[centerIndex] = highPassKernel[centerIndex] + 1;

        // Add low-pass and high-pass kernels to form a band-reject kernel
        double[] kernel = new double[filterOrder + 1];
        for (int kernelIndex = 0; kernelIndex <= filterOrder; kernelIndex++) {
            kernel[kernelIndex] = lowPassKernel[kernelIndex] + highPassKernel[kernelIndex];
        }

        // Change the band-reject kernel into a band-pass kernel by spectral inversion
        for (int kernelIndex = 0; kernelIndex <= filterOrder; kernelIndex++) {
            kernel[kernelIndex] = -kernel[kernelIndex];
        }
        kernel[centerIndex] = kernel[centerIndex] + 1;

        return kernel;
    }

    // ------------------------------------------------------------------
    // Chapter 17: Custom filter design
    // ------------------------------------------------------------------

    /**
     * Table 17-1: converts an aliased impulse response (1024 points) into a filter kernel of
     * kernelOrder+1 points by rotating, truncating and windowing. The kernel resides in
     * result[0] through result[kernelOrder]; the rest are zero. The original used kernelOrder = 40.
     */
    public static double[] customFilterDesign(double[] aliasedImpulseResponse, int kernelOrder) {
        int numPoints = aliasedImpulseResponse.length;
        double[] rotated = new double[numPoints];

        // Shift (rotate) the signal kernelOrder/2 points to the right
        for (int sampleIndex = 0; sampleIndex < numPoints; sampleIndex++) {
            int rotatedIndex = sampleIndex + kernelOrder / 2;
            if (rotatedIndex > numPoints - 1) {
                rotatedIndex = rotatedIndex - numPoints;
            }
            rotated[rotatedIndex] = aliasedImpulseResponse[sampleIndex];
        }

        // Truncate and window the signal
        for (int sampleIndex = 0; sampleIndex < numPoints; sampleIndex++) {
            if (sampleIndex <= kernelOrder) {
                rotated[sampleIndex] = rotated[sampleIndex]
                        * (0.54 - 0.46 * Math.cos(2 * Math.PI * sampleIndex / kernelOrder));
            } else {
                rotated[sampleIndex] = 0;
            }
        }
        return rotated;
    }

    // ------------------------------------------------------------------
    // Chapter 18: FFT convolution
    // ------------------------------------------------------------------

    /**
     * Table 18-1: FFT convolution by the overlap-add method with 1024 point FFTs. The original
     * convolved a 10 million point signal with a 400 point kernel, i.e. 625 samples per segment.
     * Here the signal can have any length; the result has signal.length + kernel.length - 1 points.
     */
    public static double[] fftConvolution(double[] inputSignal, double[] filterKernel) {
        final int fftSize = SIGNAL_LENGTH;
        final int numFrequencies = fftSize / 2 + 1;
        int overlapLength = filterKernel.length - 1;
        int segmentLength = fftSize - overlapLength;
        int numSegments = (inputSignal.length + segmentLength - 1) / segmentLength;

        double[] timeDomain = new double[fftSize];
        double[] real = new double[fftSize];
        double[] imaginary = new double[fftSize];
        double[] overlap = new double[overlapLength];
        double[] responseReal = new double[numFrequencies];
        double[] responseImaginary = new double[numFrequencies];
        double[] output = new double[numSegments * segmentLength + overlapLength];

        // Find and store the filter's frequency response
        System.arraycopy(filterKernel, 0, real, 0, filterKernel.length);
        fft(real, imaginary, fftSize);
        for (int freqIndex = 0; freqIndex < numFrequencies; freqIndex++) {
            responseReal[freqIndex] = real[freqIndex];
            responseImaginary[freqIndex] = imaginary[freqIndex];
        }

        // Process each segment
        for (int segmentIndex = 0; segmentIndex < numSegments; segmentIndex++) {
            // Load the next input segment, zero padded, and take its FFT
            Arrays.fill(timeDomain, 0.0);
            int segmentStart = segmentIndex * segmentLength;
            int segmentCount = Math.min(segmentLength, inputSignal.length - segmentStart);
            System.arraycopy(inputSignal, segmentStart, timeDomain, 0, segmentCount);
            System.arraycopy(timeDomain, 0, real, 0, fftSize);
            Arrays.fill(imaginary, 0.0);
            fft(real, imaginary, fftSize);

            // Multiply the frequency spectrum by the frequency response
            for (int freqIndex = 0; freqIndex < numFrequencies; freqIndex++) {
                double tempReal = real[freqIndex] * responseReal[freqIndex]
                        - imaginary[freqIndex] * responseImaginary[freqIndex];
                imaginary[freqIndex] = real[freqIndex] * responseImaginary[freqIndex]
                        + imaginary[freqIndex] * responseReal[freqIndex];
                real[freqIndex] = tempReal;
            }

            // Inverse FFT (Table 12-6) back to the time domain
            inverseFftForRealSignals(real, imaginary, fftSize);
            System.arraycopy(real, 0, timeDomain, 0, fftSize);

            // Add the last segment's overlap to this segment
            for (int sampleIndex = 0; sampleIndex < overlapLength; sampleIndex++) {
                timeDomain[sampleIndex] = timeDomain[sampleIndex] + overlap[sampleIndex];
            }

            // Save the samples that will overlap the next segment
            for (int sampleIndex = segmentLength; sampleIndex < fftSize; sampleIndex++) {
                overlap[sampleIndex - segmentLength] = timeDomain[sampleIndex];
            }

            // Output the segmentLength samples
            System.arraycopy(timeDomain, 0, output, segmentStart, segmentLength);
        }

        // Output all samples in the overlap buffer
        System.arraycopy(overlap, 0, output, numSegments * segmentLength, overlapLength);

        return Arrays.copyOf(output, inputSignal.length + filterKernel.length - 1);
    }

    // ------------------------------------------------------------------
    // Chapter 19: Recursive filters
    // ------------------------------------------------------------------

    /** Table 19-1: recursive filter. Output samples 0 and 1 are zero, as in the original. */
    public static double[] recursiveFilter(double[] inputSignal, double[] aCoefficients, double[] bCoefficients) {
        double[] outputSignal = new double[inputSignal.length];

        for (int sampleIndex = 2; sampleIndex < inputSignal.length; sampleIndex++) {
            outputSignal[sampleIndex] = aCoefficients[0] * inputSignal[sampleIndex]
                    + aCoefficients[1] * inputSignal[sampleIndex - 1]
                    + aCoefficients[2] * inputSignal[sampleIndex - 2]
                    + bCoefficients[1] * outputSignal[sampleIndex - 1]
                    + bCoefficients[2] * outputSignal[sampleIndex - 2];
        }
        return outputSignal;
    }

    // ------------------------------------------------------------------
    // Chapter 20: Chebyshev filters
    // ------------------------------------------------------------------

    /**
     * Table 20-4: Chebyshev filter recursion coefficient calculation. The original prompted
     * for four values with INPUT; they are parameters here.
     *
     * @param cutoffFrequency 0 to 0.5
     * @param highPass        false for a low-pass filter, true for a high-pass filter
     * @param percentRipple   0 to 29
     * @param numPoles        2, 4, ... 20
     * @return the "a" and "b" coefficients, 21 elements each (index 0 to 20)
     */
    public static RecursionCoefficients chebyshevCoefficients(
            double cutoffFrequency, boolean highPass, double percentRipple, int numPoles) {
        final int workSize = 23;
        double[] aCoefficients = new double[workSize];
        double[] bCoefficients = new double[workSize];
        aCoefficients[2] = 1;
        bCoefficients[2] = 1;

        // Loop for each pole-pair
        for (int poleIndex = 1; poleIndex <= numPoles / 2; poleIndex++) {
            StageCoefficients stage = chebyshevStage(cutoffFrequency, highPass, percentRipple, numPoles, poleIndex);

            // Add coefficients to the cascade
            double[] tempA = aCoefficients.clone();
            double[] tempB = bCoefficients.clone();
            for (int coefIndex = 2; coefIndex <= 22; coefIndex++) {
                aCoefficients[coefIndex] = stage.a0() * tempA[coefIndex]
                        + stage.a1() * tempA[coefIndex - 1]
                        + stage.a2() * tempA[coefIndex - 2];
                bCoefficients[coefIndex] = tempB[coefIndex]
                        - stage.b1() * tempB[coefIndex - 1]
                        - stage.b2() * tempB[coefIndex - 2];
            }
        }

        // Finish combining coefficients
        bCoefficients[2] = 0;
        for (int coefIndex = 0; coefIndex <= 20; coefIndex++) {
            aCoefficients[coefIndex] = aCoefficients[coefIndex + 2];
            bCoefficients[coefIndex] = -bCoefficients[coefIndex + 2];
        }

        // Normalize the gain
        double sumA = 0;
        double sumB = 0;
        for (int coefIndex = 0; coefIndex <= 20; coefIndex++) {
            if (!highPass) {
                sumA += aCoefficients[coefIndex];
                sumB += bCoefficients[coefIndex];
            } else {
                double alternatingSign = (coefIndex % 2 == 0) ? 1.0 : -1.0;
                sumA += aCoefficients[coefIndex] * alternatingSign;
                sumB += bCoefficients[coefIndex] * alternatingSign;
            }
        }
        double gain = sumA / (1 - sumB);
        for (int coefIndex = 0; coefIndex <= 20; coefIndex++) {
            aCoefficients[coefIndex] = aCoefficients[coefIndex] / gain;
        }

        return new RecursionCoefficients(
                Arrays.copyOf(aCoefficients, 21), Arrays.copyOf(bCoefficients, 21));
    }

    /** Table 20-5: coefficients of one pole-pair stage (poleIndex runs from 1 to numPoles/2). */
    private static StageCoefficients chebyshevStage(
            double cutoffFrequency, boolean highPass, double percentRipple, int numPoles, int poleIndex) {

        // Calculate the pole location on the unit circle
        double poleReal = -Math.cos(Math.PI / (numPoles * 2) + (poleIndex - 1) * Math.PI / numPoles);
        double poleImaginary = Math.sin(Math.PI / (numPoles * 2) + (poleIndex - 1) * Math.PI / numPoles);

        // Warp from a circle to an ellipse
        if (percentRipple != 0) {
            double rippleFactor = 100.0 / (100.0 - percentRipple);
            double epsilon = Math.sqrt(rippleFactor * rippleFactor - 1);
            double sinhArgument = (1.0 / numPoles)
                    * Math.log((1.0 / epsilon) + Math.sqrt((1.0 / (epsilon * epsilon)) + 1));
            double coshArgument = (1.0 / numPoles)
                    * Math.log((1.0 / epsilon) + Math.sqrt((1.0 / (epsilon * epsilon)) - 1));
            coshArgument = (Math.exp(coshArgument) + Math.exp(-coshArgument)) / 2;
            poleReal = poleReal * ((Math.exp(sinhArgument) - Math.exp(-sinhArgument)) / 2) / coshArgument;
            poleImaginary = poleImaginary * ((Math.exp(sinhArgument) + Math.exp(-sinhArgument)) / 2) / coshArgument;
        }

        // s-domain to z-domain conversion
        double tangentScale = 2 * Math.tan(0.5);
        double warpedCutoff = 2 * Math.PI * cutoffFrequency;
        double poleMagnitudeSquared = poleReal * poleReal + poleImaginary * poleImaginary;
        double denominator = 4 - 4 * poleReal * tangentScale + poleMagnitudeSquared * tangentScale * tangentScale;
        double lowPassA0 = tangentScale * tangentScale / denominator;
        double lowPassA1 = 2 * tangentScale * tangentScale / denominator;
        double lowPassA2 = tangentScale * tangentScale / denominator;
        double lowPassB1 = (8 - 2 * poleMagnitudeSquared * tangentScale * tangentScale) / denominator;
        double lowPassB2 = (-4 - 4 * poleReal * tangentScale
                - poleMagnitudeSquared * tangentScale * tangentScale) / denominator;

        // LP to LP, or LP to HP transform
        double shift;
        if (highPass) {
            shift = -Math.cos(warpedCutoff / 2 + 0.5) / Math.cos(warpedCutoff / 2 - 0.5);
        } else {
            shift = Math.sin(0.5 - warpedCutoff / 2) / Math.sin(0.5 + warpedCutoff / 2);
        }
        double shiftSquared = shift * shift;
        denominator = 1 + lowPassB1 * shift - lowPassB2 * shiftSquared;
        double a0 = (lowPassA0 - lowPassA1 * shift + lowPassA2 * shiftSquared) / denominator;
        double a1 = (-2 * lowPassA0 * shift + lowPassA1 + lowPassA1 * shiftSquared - 2 * lowPassA2 * shift)
                / denominator;
        double a2 = (lowPassA0 * shiftSquared - lowPassA1 * shift + lowPassA2) / denominator;
        double b1 = (2 * shift + lowPassB1 + lowPassB1 * shiftSquared - 2 * lowPassB2 * shift) / denominator;
        double b2 = (-shiftSquared - lowPassB1 * shift + lowPassB2) / denominator;
        if (highPass) {
            a1 = -a1;
            b1 = -b1;
        }
        return new StageCoefficients(a0, a1, a2, b1, b2);
    }

    // ------------------------------------------------------------------
    // Chapter 24: Image convolution
    // ------------------------------------------------------------------

    /**
     * Table 24-1: conventional image convolution (Eq. 24-3). The original convolved a 100 x 100
     * image with a 29 x 29 kernel to give a 128 x 128 image. Input pixels outside the image are
     * treated as zero.
     */
    public static double[][] convolveImage(double[][] inputImage, double[][] filterKernel) {
        int inputRows = inputImage.length;
        int inputCols = inputImage[0].length;
        int kernelRows = filterKernel.length;
        int kernelCols = filterKernel[0].length;
        double[][] outputImage = new double[inputRows + kernelRows - 1][inputCols + kernelCols - 1];

        for (int row = 0; row < outputImage.length; row++) {
            for (int col = 0; col < outputImage[0].length; col++) {
                double accumulator = 0;
                for (int kernelRow = 0; kernelRow < kernelRows; kernelRow++) {
                    for (int kernelCol = 0; kernelCol < kernelCols; kernelCol++) {
                        int sourceRow = row - kernelRow;
                        int sourceCol = col - kernelCol; // ERRATUM: original used the row loop variable here.
                        if (sourceRow < 0 || sourceRow >= inputRows || sourceCol < 0 || sourceCol >= inputCols) {
                            continue;
                        }
                        accumulator += filterKernel[kernelRow][kernelCol] * inputImage[sourceRow][sourceCol];
                    }
                }
                outputImage[row][col] = accumulator;
            }
        }
        return outputImage;
    }

    // ------------------------------------------------------------------
    // Chapter 25: Skeletonization
    // ------------------------------------------------------------------

    /**
     * Table 25-1: skeletonization program, in place. Object pixels have a value of 0 (black),
     * background pixels have a value of 255 (white). Six iterations are run.
     */
    public static void skeletonize(int[][] image) {
        int numRows = image.length;
        int numCols = image[0].length;

        for (int iteration = 0; iteration <= 5; iteration++) {
            // Mark the pixels that can be changed from black to white
            for (int row = 1; row <= numRows - 2; row++) {
                for (int col = 1; col <= numCols - 2; col++) {
                    markIfRemovable(image, row, col);
                }
            }
            // Change the marked pixels from black to white
            for (int row = 0; row < numRows; row++) {
                for (int col = 0; col < numCols; col++) {
                    if (image[row][col] == 1) {
                        image[row][col] = 255;
                    }
                }
            }
        }
    }

    /**
     * Table 25-2: determine if the pixel at image[row][col] can be removed. If all four rules
     * are satisfied, the pixel is set to 1, marking it for removal at the end of the iteration.
     */
    private static void markIfRemovable(int[][] image, int row, int col) {
        // RULE 1: do nothing if the pixel is already white
        if (image[row][col] == 255) {
            return;
        }

        int north = image[row - 1][col];
        int northEast = image[row - 1][col + 1];
        int east = image[row][col + 1];
        int southEast = image[row + 1][col + 1];
        int south = image[row + 1][col];
        int southWest = image[row + 1][col - 1];
        int west = image[row][col - 1];
        int northWest = image[row - 1][col - 1];

        // RULE 2: do nothing if all of the close neighbors are black
        if (north != 255 && east != 255 && south != 255 && west != 255) {
            return;
        }

        // RULE 3: do nothing if only a single neighbor pixel is black
        int blackCount = 0;
        if (northWest == 0) {
            blackCount++;
        }
        if (north == 0) {
            blackCount++;
        }
        if (northEast == 0) {
            blackCount++;
        }
        if (east == 0) {
            blackCount++;
        }
        if (southEast == 0) {
            blackCount++;
        }
        if (south == 0) {
            blackCount++;
        }
        if (southWest == 0) {
            blackCount++;
        }
        if (west == 0) {
            blackCount++;
        }
        if (blackCount == 1) {
            return;
        }

        // RULE 4: do nothing if the neighbors are unconnected. Count the black-to-white
        // transitions while moving clockwise through the 8 neighboring pixels.
        int transitionCount = 0;
        if (northWest == 0 && north > 0) {
            transitionCount++;
        }
        if (north == 0 && northEast > 0 && east > 0) {
            transitionCount++;
        }
        if (northEast == 0 && east > 0) {
            transitionCount++;
        }
        if (east == 0 && southEast > 0 && south > 0) {
            transitionCount++;
        }
        if (southEast == 0 && south > 0) {
            transitionCount++;
        }
        if (south == 0 && southWest > 0 && west > 0) {
            transitionCount++;
        }
        if (southWest == 0 && west > 0) {
            transitionCount++;
        }
        if (west == 0 && northWest > 0 && north > 0) {
            transitionCount++;
        }
        if (transitionCount > 1) {
            return;
        }

        // All rules are satisfied: mark the pixel to be set to white at the end of the iteration
        image[row][col] = 1;
    }

    // ------------------------------------------------------------------
    // Chapter 26: Neural networks
    // ------------------------------------------------------------------

    public static double sigmoid(double value) {
        return 1.0 / (1.0 + Math.exp(-value));
    }

    /**
     * Table 26-1: neural network forward pass (flow diagram of Fig. 26-5). The original had
     * 15 inputs, 4 hidden nodes and 2 output nodes. Array sizes follow the weight arrays:
     * hiddenWeights[hiddenNode][inputNode], outputWeights[outputNode][hiddenNode].
     * Indexes are 0-based here (the original ran from 1).
     */
    public static double[] evaluateNeuralNetwork(
            double[] inputValues, double[][] hiddenWeights, double[][] outputWeights) {
        double[] hiddenValues = new double[hiddenWeights.length];
        double[] outputValues = new double[outputWeights.length];

        // Find the hidden node values
        for (int hiddenNode = 0; hiddenNode < hiddenValues.length; hiddenNode++) {
            double accumulator = 0;
            for (int inputNode = 0; inputNode < inputValues.length; inputNode++) {
                accumulator += inputValues[inputNode] * hiddenWeights[hiddenNode][inputNode];
            }
            hiddenValues[hiddenNode] = sigmoid(accumulator);
        }

        // Find the output node values
        for (int outputNode = 0; outputNode < outputValues.length; outputNode++) {
            double accumulator = 0;
            for (int hiddenNode = 0; hiddenNode < hiddenValues.length; hiddenNode++) {
                accumulator += hiddenValues[hiddenNode] * outputWeights[outputNode][hiddenNode];
            }
            outputValues[outputNode] = sigmoid(accumulator);
        }
        return outputValues;
    }

    /**
     * Tables 26-2 and 26-3: neural network training (determination of weights). The network has
     * a single output (1 = vowel, 0 = otherwise), 10 hidden nodes, and one bias input equal to 1
     * appended to each image. The original used 100 pixel letter images, 260 letters,
     * 800 iterations and a step size of 0.000005.
     *
     * @param letterImages one row of pixel values per training letter
     * @param isVowel      1.0 when the letter is a vowel, otherwise 0.0
     */
    public static NeuralWeights trainNeuralNetwork(
            double[][] letterImages, double[] isVowel, int numIterations, double stepSize,
            Random random, PrintStream progressOutput) {
        final int numHiddenNodes = 10;
        int numInputNodes = letterImages[0].length + 1; // plus the bias node
        double[] inputLayer = new double[numInputNodes];
        double[] hiddenLayer = new double[numHiddenNodes];
        double[][] hiddenWeights = new double[numHiddenNodes][numInputNodes];
        double[] outputWeights = new double[numHiddenNodes];

        // Set weights to random values
        for (int hiddenNode = 0; hiddenNode < numHiddenNodes; hiddenNode++) {
            outputWeights[hiddenNode] = random.nextDouble() - 0.5; // -0.5 to 0.5
            for (int inputNode = 0; inputNode < numInputNodes; inputNode++) {
                hiddenWeights[hiddenNode][inputNode] = (random.nextDouble() - 0.5) / 1000; // -0.0005 to 0.0005
            }
        }

        // Iteration loop
        for (int iteration = 1; iteration <= numIterations; iteration++) {
            double errorSum = 0;

            for (int letterIndex = 0; letterIndex < letterImages.length; letterIndex++) {
                // Table 26-3: load the input layer, with the bias node always equal to one
                System.arraycopy(letterImages[letterIndex], 0, inputLayer, 0, numInputNodes - 1);
                inputLayer[numInputNodes - 1] = 1;
                double correct = isVowel[letterIndex];

                // Table 26-3, line 2000: find the error for this letter with the current weights
                for (int hiddenNode = 0; hiddenNode < numHiddenNodes; hiddenNode++) {
                    double accumulator = 0;
                    for (int inputNode = 0; inputNode < numInputNodes; inputNode++) {
                        accumulator += inputLayer[inputNode] * hiddenWeights[hiddenNode][inputNode];
                    }
                    hiddenLayer[hiddenNode] = sigmoid(accumulator);
                }
                double accumulator = 0;
                for (int hiddenNode = 0; hiddenNode < numHiddenNodes; hiddenNode++) {
                    accumulator += hiddenLayer[hiddenNode] * outputWeights[hiddenNode];
                }
                double outputValue = sigmoid(accumulator);

                double letterError = correct - outputValue;
                if (correct == 1) {
                    letterError = letterError * 5; // give extra weight to targets
                }
                errorSum += letterError * letterError;

                // Table 26-3, line 3000: find the new weights
                for (int hiddenNode = 0; hiddenNode < numHiddenNodes; hiddenNode++) {
                    for (int inputNode = 0; inputNode < numInputNodes; inputNode++) {
                        double outputSlope = outputValue * (1 - outputValue);
                        double hiddenSlope = hiddenLayer[hiddenNode] * (1 - hiddenLayer[hiddenNode]);
                        double outputChangePerWeight = inputLayer[inputNode] * hiddenSlope
                                * outputWeights[hiddenNode] * outputSlope;
                        hiddenWeights[hiddenNode][inputNode] += outputChangePerWeight * letterError * stepSize;
                    }
                }
                for (int hiddenNode = 0; hiddenNode < numHiddenNodes; hiddenNode++) {
                    double outputSlope = outputValue * (1 - outputValue);
                    double outputChangePerWeight = hiddenLayer[hiddenNode] * outputSlope;
                    outputWeights[hiddenNode] += outputChangePerWeight * letterError * stepSize;
                }
            }

            if (progressOutput != null) {
                progressOutput.printf("%d %.6f%n", iteration, errorSum);
            }
        }
        return new NeuralWeights(hiddenWeights, outputWeights);
    }

    // ------------------------------------------------------------------
    // Chapter 26: Iterative design of a recursive filter
    // ------------------------------------------------------------------

    /**
     * Tables 26-4 and 26-5: iterative design of a recursive filter. Uses 256 point FFTs, so the
     * desired magnitude response needs 129 points (0 to 0.5 of the sampling rate). The original
     * used 8 poles and 100 iterations, with the coefficients starting as an identity system.
     */
    public static IterativeFilterDesign designRecursiveFilterIteratively(
            double[] desiredMagnitude, int numPoles, int numIterations, PrintStream progressOutput) {
        final int numFftPoints = 256;
        final double perturbation = 0.00001;
        double stepSize = 0.2;

        double[] aCoefficients = new double[numPoles + 1];
        double[] bCoefficients = new double[numPoles + 1];
        double[] aSlope = new double[numPoles + 1];
        double[] bSlope = new double[numPoles + 1];
        aCoefficients[0] = 1;

        double newError = 0;
        for (int iteration = 1; iteration <= numIterations; iteration++) {
            // Table 26-5: calculate the new recursion coefficients
            double oldError = frequencyDomainError(aCoefficients, bCoefficients, desiredMagnitude, numPoles, numFftPoints);

            // Find the error slopes for each "a" coefficient
            for (int coefIndex = 0; coefIndex <= numPoles; coefIndex++) {
                aCoefficients[coefIndex] = aCoefficients[coefIndex] + perturbation;
                double perturbedError = frequencyDomainError(
                        aCoefficients, bCoefficients, desiredMagnitude, numPoles, numFftPoints);
                aSlope[coefIndex] = (perturbedError - oldError) / perturbation;
                aCoefficients[coefIndex] = aCoefficients[coefIndex] - perturbation;
            }

            // Repeat for each "b" coefficient
            for (int coefIndex = 1; coefIndex <= numPoles; coefIndex++) {
                bCoefficients[coefIndex] = bCoefficients[coefIndex] + perturbation;
                double perturbedError = frequencyDomainError(
                        aCoefficients, bCoefficients, desiredMagnitude, numPoles, numFftPoints);
                bSlope[coefIndex] = (perturbedError - oldError) / perturbation;
                bCoefficients[coefIndex] = bCoefficients[coefIndex] - perturbation;
            }

            // Adjust coefficients to move "downhill"
            for (int coefIndex = 0; coefIndex <= numPoles; coefIndex++) {
                aCoefficients[coefIndex] = aCoefficients[coefIndex] - aSlope[coefIndex] * stepSize;
                bCoefficients[coefIndex] = bCoefficients[coefIndex] - bSlope[coefIndex] * stepSize;
            }

            newError = frequencyDomainError(aCoefficients, bCoefficients, desiredMagnitude, numPoles, numFftPoints);

            if (progressOutput != null) {
                progressOutput.printf("%d %.8f %.8f%n", iteration, newError, stepSize);
            }
            if (newError > oldError) {
                stepSize = stepSize / 2;
            }
        }
        return new IterativeFilterDesign(aCoefficients, bCoefficients, newError);
    }

    /** Table 26-5, line 3000: RMS frequency domain error of the filter's impulse response. */
    private static double frequencyDomainError(
            double[] aCoefficients, double[] bCoefficients, double[] desiredMagnitude,
            int numPoles, int numFftPoints) {
        final int impulsePosition = 12;
        double[] real = new double[numFftPoints];
        double[] imaginary = new double[numFftPoints];

        // Load a shifted impulse into imaginary[]
        imaginary[impulsePosition] = 1;

        // Calculate the impulse response (into real[])
        for (int sampleIndex = impulsePosition; sampleIndex < numFftPoints; sampleIndex++) {
            for (int coefIndex = 0; coefIndex <= numPoles; coefIndex++) {
                real[sampleIndex] = real[sampleIndex]
                        + aCoefficients[coefIndex] * imaginary[sampleIndex - coefIndex]
                        + bCoefficients[coefIndex] * real[sampleIndex - coefIndex];
            }
        }
        imaginary[impulsePosition] = 0;

        // Calculate the FFT (Table 12-4)
        fft(real, imaginary, numFftPoints);

        // Find the frequency domain error
        double error = 0;
        for (int freqIndex = 0; freqIndex <= numFftPoints / 2; freqIndex++) {
            double magnitude = Math.sqrt(real[freqIndex] * real[freqIndex] + imaginary[freqIndex] * imaginary[freqIndex]);
            double difference = magnitude - desiredMagnitude[freqIndex];
            error += difference * difference;
        }
        return Math.sqrt(error / (numFftPoints / 2 + 1));
    }
}
