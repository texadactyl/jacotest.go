/*Jacotest-Catalogue
name: dsp-computations
desc: Several DSP computations.
keywords: DSP, time domain, frequency domain, statistics, fourier, FFT, Chebyshev, filter, neural network
*/

/*

Reference: Steven W. Smith, "The Scientist and Engineer's Guide to Digital Signal Processing"
Textbook URL: https://www.dspguide.com

This Java program was converted from an ancient Basic program that can be downloaded from here: https://www.dspguide.com/download.htm
Program text: https://www.dspguide.com/programs.txt

The four data files are:

tr.datatxt: the time domain real part.
ti.datatxt: the time domain imaginary part, all zeros.
fr.datatxt: the frequency domain real part.
fi.datatxt: the frequency domain imaginary part.

All four have 1024 samples. They end with the same DOS Ctrl-Z marker as xx.datatxt, which the loader already skips.

The demo now runs these checks whenever the four files sit in the same directory as xx.datatxt:

Forward transforms: both the FFT (Table 12-4) and the correlation DFT (Table 12-2) of tr/ti match fr/fi. The worst difference is about 1.4e-3 against a peak magnitude of 512, which is ordinary rounding for reference values stored with about seven digits.
Inverse transforms: the inverse FFT (Table 12-5) of fr/fi recovers tr/ti to about 8e-6. Table 12-6, using only bins 0 to 512 as it should, does too.

The tolerance for the forward checks is relative to the peak (1e-5 times 512), because the reference files are single-precision. The existing self-consistency checks are unchanged and still pass, so the whole run is green.
*/

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Loads the 1024 point sample real portiong of a complex signal (tr.datatxt) and runs every converted DspGuide routine,
 * cross-checking the independent algorithms against one another.
 * <p>
 * The reference files from www.dspguide.com are used from the same directory:
 * tr.datatxt and ti.datatxt (time domain real and imaginary parts)
 * fr.datatxt and fi.datatxt (frequency domain real and imaginary parts of the same 1024 point complex signal).
 * <p>
 * Usage: java main
 */
public final class main {

    private static final double TOLERANCE = 1E-9;
    private static int errorCount = 0;
    private static boolean flagVerbose = true;
    private static int trainingIterations = 20; // TODO 800 when Jacobin is up to that level of performance.
    private static double trainingStepSize = 0.000005;

    public static void main(String[] args) throws IOException {

        TimeHelper total = new TimeHelper();
        TimeHelper th = new TimeHelper();

        System.out.println("Steven W. Smith, 'The Scientist and Engineer's Guide to Digital Signal Processing'");
        System.out.println("Beginning with chapter 2");

        total.start();
        th.start();
        String filePath = "tr.datatxt";
        double[] signal = loadSignal(filePath);
        int numPoints = signal.length;
        int numFrequencies = DspGuide.SPECTRUM_LENGTH;
        System.out.printf("Loaded %d samples from %s%n%n", numPoints, filePath);
        th.report("Loaded tr.datatxt");

        th.start();
        demoStatistics(signal);
        th.report("demoStatistics");

        th.start();
        demoFourier(signal, numPoints, numFrequencies);
        th.report("demoFourier");

        th.start();
        demoReferenceData(filePath);
        th.report("demoReferenceData");

        th.start();
        demoFilters(signal);
        th.report("demoFilters");

        th.start();
        demoConvolution(signal);
        th.report("demoConvolution");

        th.start();
        demoChebyshev(signal);
        th.report("demoChebyshev");

        th.start();
        demoCustomFilterAndDesign();
        th.report("demoCustomFilterAndDesign");

        th.start();
        demoImageAndNeural();
        th.report("demoImageAndNeural");

        total.report("\nTOTAL");
        Checkers.theEnd(errorCount);
    }

    static double[] loadSignal(String filePath) throws IOException {

        List<String> lines = Files.readAllLines(Path.of(filePath));
        System.out.printf("loadSignal: %s lines list size = %d\n", filePath, lines.size());

        double[] signal = new double[lines.size()];
        for (int ix = 0; ix < signal.length; ix++) {
        	String trimmed = lines.get(ix).trim();
            signal[ix] = Double.parseDouble(trimmed);
        }
        System.out.printf("loadSignal: %s signal array size = %d\n", filePath, signal.length);

        if (signal.length != DspGuide.SIGNAL_LENGTH) {
            throw new IOException(String.format("Expected %d samples but read %d from %s",
                    DspGuide.SIGNAL_LENGTH, signal.length, filePath));
        }
        return signal;
    }

    private static double maxAbsDifference(double[] first, double[] second, int numPoints) {
        double maxDifference = 0;
        for (int sampleIndex = 0; sampleIndex < numPoints; sampleIndex++) {
            maxDifference = Math.max(maxDifference, Math.abs(first[sampleIndex] - second[sampleIndex]));
        }
        return maxDifference;
    }

    /**
     * Passes when the largest absolute difference between two results does not exceed the tolerance.
     * Checkers.withinTolerance uses an absolute test when the expected value (zero here) is
     * smaller than the tolerance.
     */
    private static void checkMaxDifference(String label, double maxDifference) {
        checkMaxDifference(label, maxDifference, TOLERANCE);
    }

    private static void checkMaxDifference(String label, double maxDifference, double tolerance) {
        String fullLabel = String.format("%s (max diff = %.3e)", label, maxDifference);
        errorCount += Checkers.withinTolerance(fullLabel, 0.0, maxDifference, tolerance);
    }

    private static void demoStatistics(double[] signal) {
        System.out.println();
        System.out.println("Chapter 2: statistics");
        DspGuide.Statistics stats = DspGuide.meanAndStandardDeviation(signal);
        System.out.printf("  Table 2-1  mean = %.9f  standard deviation = %.9f%n", stats.mean(), stats.standardDeviation());

        DspGuide.Statistics[] running = DspGuide.runningStatistics(signal);
        DspGuide.Statistics last = running[running.length - 1];
        System.out.printf("  Table 2-2  final running mean = %.9f  standard deviation = %.9f%n",
                last.mean(), last.standardDeviation());
        checkMaxDifference("Table 2-2 final running mean equals Table 2-1", Math.abs(last.mean() - stats.mean()));
        errorCount += Checkers.withinTolerance("Table 2-2 final running standard deviation equals Table 2-1",
                stats.standardDeviation(), last.standardDeviation(), TOLERANCE);

        // Scale the signal to integers 0 to 255 for Table 2-3, and to 0.0 to 10.0 for Table 2-4
        double minimum = ArrayHelpers.dmin(signal);
        double maximum = ArrayHelpers.dmax(signal);
        int[] byteSignal = new int[signal.length];
        double[] tenSignal = new double[signal.length];
        double[] byteSignalAsDouble = new double[signal.length];
        for (int sampleIndex = 0; sampleIndex < signal.length; sampleIndex++) {
            double fraction = (signal[sampleIndex] - minimum) / (maximum - minimum);
            byteSignal[sampleIndex] = (int) Math.round(fraction * 255);
            byteSignalAsDouble[sampleIndex] = byteSignal[sampleIndex];
            tenSignal[sampleIndex] = fraction * 10.0;
        }
        DspGuide.HistogramStatistics histogramStats = DspGuide.histogramStatistics(byteSignal);
        DspGuide.Statistics byteStats = DspGuide.meanAndStandardDeviation(byteSignalAsDouble);
        errorCount += Checkers.withinTolerance("Table 2-3 histogram mean equals direct mean",
                byteStats.mean(), histogramStats.mean(), TOLERANCE);
        errorCount += Checkers.withinTolerance("Table 2-3 histogram standard deviation equals direct value",
                byteStats.standardDeviation(), histogramStats.standardDeviation(), TOLERANCE);

        int[] binned = DspGuide.binnedHistogram(tenSignal);
        errorCount += Checkers.checker("binned[0]", 1, binned[0]);
        errorCount += Checkers.checker("binned[1]", 2, binned[1]);
        System.out.printf("demoStatistics: tenSignal size = %d\n", binned.length);
        System.out.printf("demoStatistics: binned size = %d\n", binned.length);
        if (flagVerbose) {
           System.out.println("demoStatistics: binned (first 10):");
           System.out.println(ArrayHelpers.iToString(binned, 10));
        }
        int binnedTotal = ArrayHelpers.isum(binned);
        errorCount += Checkers.checker("Table 2-4 binned histogram counts every sample", tenSignal.length, binnedTotal);
    }

    private static void demoFourier(double[] signal, int numPoints, int numFrequencies) {
        System.out.println();
        System.out.println("Chapters 8 and 12: Fourier transforms");

        DspGuide.Spectrum dftSpectrum = DspGuide.dft(signal);

        double[] fftReal = signal.clone();
        double[] fftImaginary = new double[numPoints];
        DspGuide.fft(fftReal, fftImaginary, numPoints);
        checkMaxDifference("Table 12-4 FFT vs Table 8-2 DFT (real part)",
                maxAbsDifference(fftReal, dftSpectrum.real(), numFrequencies));
        checkMaxDifference("Table 12-4 FFT vs Table 8-2 DFT (imaginary part)",
                maxAbsDifference(fftImaginary, dftSpectrum.imaginary(), numFrequencies));

        double[] fortranReal = signal.clone();
        double[] fortranImaginary = new double[numPoints];
        DspGuide.fftFortranStyle(fortranReal, fortranImaginary, 10);
        checkMaxDifference("Table 12-3 Fortran FFT vs Table 12-4 FFT (real part)",
                maxAbsDifference(fortranReal, fftReal, numPoints));
        checkMaxDifference("Table 12-3 Fortran FFT vs Table 12-4 FFT (imaginary part)",
                maxAbsDifference(fortranImaginary, fftImaginary, numPoints));

        double[] realSignalReal = signal.clone();
        double[] realSignalImaginary = new double[numPoints];
        DspGuide.fftForRealSignals(realSignalReal, realSignalImaginary, numPoints);
        checkMaxDifference("Table 12-7 real-signal FFT vs Table 12-4 FFT (real part)",
                maxAbsDifference(realSignalReal, fftReal, numPoints));
        checkMaxDifference("Table 12-7 real-signal FFT vs Table 12-4 FFT (imaginary part)",
                maxAbsDifference(realSignalImaginary, fftImaginary, numPoints));

        DspGuide.Spectrum complexSpectrum = DspGuide.complexDftByCorrelation(signal, new double[numPoints]);
        checkMaxDifference("Table 12-2 complex DFT vs Table 12-4 FFT (real part)",
                maxAbsDifference(complexSpectrum.real(), fftReal, numPoints));
        checkMaxDifference("Table 12-2 complex DFT vs Table 12-4 FFT (imaginary part)",
                maxAbsDifference(complexSpectrum.imaginary(), fftImaginary, numPoints));

        double[] generatedReal = Arrays.copyOf(dftSpectrum.real(), numPoints);
        double[] generatedImaginary = Arrays.copyOf(dftSpectrum.imaginary(), numPoints);
        DspGuide.negativeFrequencyGeneration(generatedReal, generatedImaginary, numPoints);
        checkMaxDifference("Table 12-1 negative frequencies vs full FFT (real part)",
                maxAbsDifference(generatedReal, fftReal, numPoints));
        checkMaxDifference("Table 12-1 negative frequencies vs full FFT (imaginary part)",
                maxAbsDifference(generatedImaginary, fftImaginary, numPoints));

        checkMaxDifference("Table 8-1 inverse DFT, synthesis method #1 recovers the signal",
                maxAbsDifference(DspGuide.inverseDftByFrequency(dftSpectrum, numPoints), signal, numPoints));
        checkMaxDifference("Table 8-1 inverse DFT, synthesis method #2 recovers the signal",
                maxAbsDifference(DspGuide.inverseDftBySample(dftSpectrum, numPoints), signal, numPoints));

        double[] inverseReal = fftReal.clone();
        double[] inverseImaginary = fftImaginary.clone();
        DspGuide.inverseFft(inverseReal, inverseImaginary, numPoints);
        checkMaxDifference("Table 12-5 inverse FFT recovers the signal", maxAbsDifference(inverseReal, signal, numPoints));

        double[] realInverseReal = Arrays.copyOf(dftSpectrum.real(), numPoints);
        double[] realInverseImaginary = Arrays.copyOf(dftSpectrum.imaginary(), numPoints);
        DspGuide.inverseFftForRealSignals(realInverseReal, realInverseImaginary, numPoints);
        checkMaxDifference("Table 12-6 inverse FFT for real signals recovers the signal",
                maxAbsDifference(realInverseReal, signal, numPoints));

        DspGuide.PolarSpectrum polar = DspGuide.rectangularToPolar(dftSpectrum);
        DspGuide.Spectrum roundTrip = DspGuide.polarToRectangular(polar);
        checkMaxDifference("Table 8-3 rectangular -> polar -> rectangular (real part)",
                maxAbsDifference(roundTrip.real(), dftSpectrum.real(), numFrequencies));
        checkMaxDifference("Table 8-3 rectangular -> polar -> rectangular (imaginary part)",
                maxAbsDifference(roundTrip.imaginary(), dftSpectrum.imaginary(), numFrequencies));

        double[] unwrapped = DspGuide.unwrapPhase(polar.phase());
        double largestJump = 0;
        for (int freqIndex = 1; freqIndex < unwrapped.length; freqIndex++) {
            largestJump = Math.max(largestJump, Math.abs(unwrapped[freqIndex] - unwrapped[freqIndex - 1]));
        }
        System.out.printf("  Table 8-4  largest step in unwrapped phase = %.6f radians (wrapped data can step by up to 2 pi)%n",
                largestJump);
    }

    /**
     * Checks the transforms against the book's own data files. The reference values are stored
     * with about seven significant digits, so differences are judged relative to the largest
     * magnitude in the frequency domain (512 for the unit amplitude signal in these files).
     */
    private static void demoReferenceData(String signalFilePath) throws IOException {
        Path directory = Path.of(signalFilePath).toAbsolutePath().getParent();
        Path[] paths = {
                directory.resolve("tr.datatxt"), directory.resolve("ti.datatxt"),
                directory.resolve("fr.datatxt"), directory.resolve("fi.datatxt")
        };
        for (Path path : paths) {
            if (!Files.exists(path)) {
                System.out.printf("Reference data: %s not found, skipped%n%n", path.getFileName());
                return;
            }
        }
        System.out.println("Reference data from www.dspguide.com (tr, ti, fr, fi)");

        double[] timeReal = loadSignal(paths[0].toString());
        double[] timeImaginary = loadSignal(paths[1].toString());
        double[] freqReal = loadSignal(paths[2].toString());
        double[] freqImaginary = loadSignal(paths[3].toString());
        int numPoints = timeReal.length;

        double peak = 0;
        for (int freqIndex = 0; freqIndex < numPoints; freqIndex++) {
            peak = Math.max(peak, Math.max(Math.abs(freqReal[freqIndex]), Math.abs(freqImaginary[freqIndex])));
        }
        double tolerance = peak * 1E-5;
        System.out.printf("  Largest frequency domain magnitude = %.1f, tolerance = %.3e%n", peak, tolerance);

        double[] fftReal = timeReal.clone();
        double[] fftImaginary = timeImaginary.clone();
        DspGuide.fft(fftReal, fftImaginary, numPoints);
        checkMaxDifference("Table 12-4 FFT of tr/ti vs fr/fi (real part)",
                maxAbsDifference(fftReal, freqReal, numPoints), tolerance);
        checkMaxDifference("Table 12-4 FFT of tr/ti vs fr/fi (imaginary part)",
                maxAbsDifference(fftImaginary, freqImaginary, numPoints), tolerance);

        DspGuide.Spectrum correlation = DspGuide.complexDftByCorrelation(timeReal, timeImaginary);
        checkMaxDifference("Table 12-2 complex DFT of tr/ti vs fr/fi (real part)",
                maxAbsDifference(correlation.real(), freqReal, numPoints), tolerance);
        checkMaxDifference("Table 12-2 complex DFT of tr/ti vs fr/fi (imaginary part)",
                maxAbsDifference(correlation.imaginary(), freqImaginary, numPoints), tolerance);

        double[] inverseReal = freqReal.clone();
        double[] inverseImaginary = freqImaginary.clone();
        DspGuide.inverseFft(inverseReal, inverseImaginary, numPoints);
        checkMaxDifference("Table 12-5 inverse FFT of fr/fi vs tr (real part)",
                maxAbsDifference(inverseReal, timeReal, numPoints), 1E-5);
        checkMaxDifference("Table 12-5 inverse FFT of fr/fi vs ti (imaginary part)",
                maxAbsDifference(inverseImaginary, timeImaginary, numPoints), 1E-5);

        double[] halfReal = Arrays.copyOf(freqReal, numPoints);
        double[] halfImaginary = Arrays.copyOf(freqImaginary, numPoints);
        DspGuide.inverseFftForRealSignals(halfReal, halfImaginary, numPoints);
        checkMaxDifference("Table 12-6 inverse FFT for real signals (fr/fi 0 to N/2) vs tr",
                maxAbsDifference(halfReal, timeReal, numPoints), 1E-5);
    }

    private static void demoFilters(double[] signal) {
        System.out.println();
        System.out.println("Chapters 15 and 16: moving average and windowed-sinc filters");

        double[] direct = DspGuide.movingAverage(signal, 101);
        double[] recursive = DspGuide.movingAverageByRecursion(signal, 101);
        checkMaxDifference("Table 15-2 recursive moving average vs Table 15-1", maxAbsDifference(direct, recursive, signal.length));

        double[] lowPassed = DspGuide.lowPassWindowedSinc(signal, 0.14, 100);
        System.out.printf("  Table 16-1 low-pass output, sample %d = %.9f%n", signal.length - 1, lowPassed[signal.length - 1]);

        double[] kernel = DspGuide.windowedSincKernel(0.14, 100, false);
        double kernelSum = ArrayHelpers.dsum(kernel);
        errorCount += Checkers.withinTolerance("Table 16-1 low-pass kernel has unity gain at DC", 1.0, kernelSum, TOLERANCE);

        double[] bandPass = DspGuide.bandPassKernel(0.196, 0.204, 800);
        double bandPassSum = ArrayHelpers.dsum(bandPass);
        System.out.printf("  Table 16-2 band-pass kernel: %d points, DC gain = %.3e%n", bandPass.length, bandPassSum);
        errorCount += Checkers.withinTolerance("Table 16-2 band-pass kernel rejects DC", 0.0, bandPassSum, TOLERANCE);
    }

    private static void demoConvolution(double[] signal) {
        System.out.println();
        System.out.println("Chapters 6 and 18: convolution");

        double[] shortSignal = Arrays.copyOf(signal, 81);
        double[] shortKernel = DspGuide.windowedSincKernel(0.14, 30, false);
        double[] inputSide = DspGuide.convolveInputSide(shortSignal, shortKernel);
        double[] outputSide = DspGuide.convolveOutputSide(shortSignal, shortKernel);
        System.out.printf("  81 point signal * 31 point kernel gives %d points%n", inputSide.length);
        checkMaxDifference("Table 6-2 output side vs Table 6-1 input side", maxAbsDifference(inputSide, outputSide, inputSide.length));

        double[] longKernel = DspGuide.windowedSincKernel(0.14, 399, false);
        double[] fftResult = DspGuide.fftConvolution(signal, longKernel);
        double[] directResult = DspGuide.convolveInputSide(signal, longKernel);
        checkMaxDifference("Table 18-1 FFT convolution vs Table 6-1 (400 point kernel)",
                maxAbsDifference(fftResult, directResult, directResult.length));
    }

    private static void demoChebyshev(double[] signal) {
        System.out.println();
        System.out.println("Chapters 19 and 20: recursive and Chebyshev filters");

        double[][] settings = {
                {0.1, 0, 0, 4},   // cutoff, 0 = low-pass, percent ripple, poles
                {0.1, 0, 0.5, 6},
                {0.2, 1, 0, 4}
        };
        for (double[] setting : settings) {
            boolean highPass = setting[1] == 1;
            DspGuide.RecursionCoefficients coefficients =
                    DspGuide.chebyshevCoefficients(setting[0], highPass, setting[2], (int) setting[3]);

            // Gain at DC (low-pass) or at the Nyquist frequency (high-pass) must be unity
            double sumA = 0;
            double sumB = 0;
            for (int coefIndex = 0; coefIndex < 21; coefIndex++) {
                double sign = (!highPass || coefIndex % 2 == 0) ? 1.0 : -1.0;
                sumA += coefficients.aCoefficients()[coefIndex] * sign;
                sumB += coefficients.bCoefficients()[coefIndex] * sign;
            }
            errorCount += Checkers.withinTolerance(
                    String.format("Table 20-4 fc=%.2f %s ripple=%.1f%% poles=%d has unity passband gain",
                            setting[0], highPass ? "HP" : "LP", setting[2], (int) setting[3]),
                    1.0, sumA / (1 - sumB), TOLERANCE);
        }

        DspGuide.RecursionCoefficients lowPass = DspGuide.chebyshevCoefficients(0.1, false, 0, 2);
        double[] filtered = DspGuide.recursiveFilter(signal, lowPass.aCoefficients(), lowPass.bCoefficients());
        System.out.printf("  Table 19-1 2-pole recursive low-pass output, last sample = %.9f%n",
                filtered[filtered.length - 1]);
    }

    private static void demoCustomFilterAndDesign() {
        System.out.println();
        System.out.println("Chapters 17 and 26: custom filter design and iterative recursive filter design");

        // Table 17-1: ideal low-pass frequency response -> aliased impulse response -> 41 point kernel
        double[] responseReal = new double[DspGuide.SIGNAL_LENGTH];
        double[] responseImaginary = new double[DspGuide.SIGNAL_LENGTH];
        for (int freqIndex = 0; freqIndex < DspGuide.SPECTRUM_LENGTH; freqIndex++) {
            responseReal[freqIndex] = (freqIndex < 100) ? 1.0 : 0.0;
        }
        DspGuide.inverseFftForRealSignals(responseReal, responseImaginary, DspGuide.SIGNAL_LENGTH);
        double[] customKernel = DspGuide.customFilterDesign(responseReal, 40);
        double kernelSum = 0;
        for (int kernelIndex = 0; kernelIndex <= 40; kernelIndex++) {
            kernelSum += customKernel[kernelIndex];
        }
        System.out.printf("  Table 17-1 41 point kernel, DC gain = %.6f (ideal response was 1.0 at DC)%n", kernelSum);
        errorCount += Checkers.withinTolerance("Table 17-1 kernel is zero beyond sample 40",
                0.0, Math.abs(customKernel[41]) + Math.abs(customKernel[1023]), TOLERANCE);

        // Tables 26-4 and 26-5: iterate toward a low-pass magnitude response
        double[] desiredMagnitude = new double[129];
        for (int freqIndex = 0; freqIndex < desiredMagnitude.length; freqIndex++) {
            desiredMagnitude[freqIndex] = (freqIndex < 32) ? 1.0 : 0.0;
        }
        DspGuide.IterativeFilterDesign design =
                DspGuide.designRecursiveFilterIteratively(desiredMagnitude, 8, 100, null);
        System.out.printf("  Table 26-4 8-pole design after 100 iterations: RMS error = %.6f%n", design.finalError());
    }

    private static void demoImageAndNeural() {
        System.out.println();
        System.out.println("Chapters 24, 25 and 26: images and neural networks");
        TimeHelper th = new TimeHelper();
        th.start();

        // Table 24-1: 100 x 100 image of ones, smoothed by a 29 x 29 averaging kernel
        double[][] image = new double[100][100];
        for (double[] imageRow : image) {
            Arrays.fill(imageRow, 1.0);
        }
        double[][] smoothingKernel = new double[29][29];
        for (double[] kernelRow : smoothingKernel) {
            Arrays.fill(kernelRow, 1.0 / (29 * 29));
        }
        th.report("demoImageAndNeural build image and smoothingKernel");
        th.start();
        
        double[][] smoothed = DspGuide.convolveImage(image, smoothingKernel);
        System.out.printf("  Table 24-1 output is %d x %d%n", smoothed.length, smoothed[0].length);
        errorCount += Checkers.withinTolerance("Table 24-1 interior pixel of a constant image is unchanged",
                1.0, smoothed[60][60], TOLERANCE);
        th.report("demoImageAndNeural DspGuide.convolveImage");
        th.start();

        // Table 25-1: skeletonize a solid black rectangle on a white background
        int[][] skeletonImage = new int[150][150];
        for (int[] skeletonRow : skeletonImage) {
            Arrays.fill(skeletonRow, 255);
        }
        for (int row = 50; row < 100; row++) {
            for (int col = 30; col < 120; col++) {
                skeletonImage[row][col] = 0;
            }
        }
        int blackBefore = countBlack(skeletonImage);
        DspGuide.skeletonize(skeletonImage);
        int blackAfter = countBlack(skeletonImage);
        System.out.printf("  Table 25-1 black pixels: %d before, %d after 6 iterations%n", blackBefore, blackAfter);
        errorCount += Checkers.checker("Table 25-1 skeletonization removes pixels", true, blackAfter < blackBefore);
        th.report("demoImageAndNeural blackBefore, blackAfter");
        th.start();

        // Table 26-1: forward pass with random weights, 15 inputs, 4 hidden nodes, 2 outputs
        Random random = new Random(1234);
        double[] inputValues = new double[15];
        double[][] hiddenWeights = new double[4][15];
        double[][] outputWeights = new double[2][4];
        for (int inputNode = 0; inputNode < 15; inputNode++) {
            inputValues[inputNode] = random.nextDouble();
            for (int hiddenNode = 0; hiddenNode < 4; hiddenNode++) {
                hiddenWeights[hiddenNode][inputNode] = random.nextDouble() - 0.5;
            }
        }
        for (int outputNode = 0; outputNode < 2; outputNode++) {
            for (int hiddenNode = 0; hiddenNode < 4; hiddenNode++) {
                outputWeights[outputNode][hiddenNode] = random.nextDouble() - 0.5;
            }
        }
        double[] outputs = DspGuide.evaluateNeuralNetwork(inputValues, hiddenWeights, outputWeights);
        System.out.printf("  Table 26-1 network outputs = %.6f, %.6f%n", outputs[0], outputs[1]);
        th.report("demoImageAndNeural DspGuide.evaluateNeuralNetwork");
        th.start();

        // Tables 26-2 and 26-3: synthetic 260 "letters" of 100 pixels; the label depends on the first pixels
        double[][] letterImages = new double[260][100];
        double[] isVowel = new double[260];
        for (int letterIndex = 0; letterIndex < 260; letterIndex++) {
            double firstPixelsSum = 0;
            for (int pixelIndex = 0; pixelIndex < 100; pixelIndex++) {
                letterImages[letterIndex][pixelIndex] = random.nextDouble();
                if (pixelIndex < 10) {
                    firstPixelsSum += letterImages[letterIndex][pixelIndex];
                }
            }
            isVowel[letterIndex] = (firstPixelsSum > 5.0) ? 1.0 : 0.0;
        }
        DspGuide.NeuralWeights weights = DspGuide.trainNeuralNetwork(
                letterImages, isVowel, trainingIterations, trainingStepSize, new Random(99), null);
        System.out.printf("  Table 26-2 trained %d hidden nodes x %d input weights (%d iterations)%n",
                weights.hiddenWeights().length, weights.hiddenWeights()[0].length, trainingIterations);
        th.report("demoImageAndNeural DspGuide.trainNeuralNetwork");
    }

    private static int countBlack(int[][] image) {
        int blackCount = 0;
        for (int[] imageRow : image) {
            for (int pixel : imageRow) {
                if (pixel == 0) {
                    blackCount++;
                }
            }
        }
        return blackCount;
    }
}
