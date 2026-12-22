# Jacotest Test Case Catalogue

This file is a catalogue of Jacotest cases (337 total). Entries appear in case-insensitive order by test case name.

| Name | Description | Keywords |
| :--- | :--- | :--- |
| `abstract-1` | Exercise the use of the member functions of abstract classes. | abstract |
| `array-copy` | Test System.arraycopy across several primitive and object array types. | System.arraycopy, arraycopy, array, primitive, object |
| `array-list-iterator` | Exercise java.util.ArrayList traversal and operations using java.util.Iterator. | ArrayList, Iterator, java.util.ArrayList, java.util.Iterator, collection |
| `arrays-1` | Benchmark and exercise array allocation and operations across multiple element types. | array, performance, loop, element-type |
| `arrays-copyof` | Test Arrays.copyOf functionality via a wrapper IntArray class. | Arrays.copyOf, array, IntArray, copy |
| `atomic-integer` | Exercise java.util.concurrent.atomic.AtomicInteger operations and updates. | AtomicInteger, atomic, concurrency, java.util.concurrent.atomic |
| `base64-mime` | Test MIME Base64 encoding and decoding with padding using java.util.Base64. | Base64, MIME, encoding, decoding, java.util.Base64 |
| `base64-std` | Test standard Base64 encoding and decoding using java.util.Base64. | Base64, encoding, decoding, byte, String, java.util.Base64 |
| `base64-url` | Test URL-safe Base64 encoding and decoding using java.util.Base64. | Base64, URL, encoding, decoding, java.util.Base64 |
| `beetlejuice` | Exercise String operations and comparisons in a loop. | String, loop, comparison |
| `benchmark-game-binary-trees` | Computer Language Benchmarks Game binary-trees benchmark using ExecutorService and recursive tree allocation. | benchmark, binary-trees, ExecutorService, Executors, recursion, tree, concurrency |
| `benchmark-game-fannkuch-redux` | Computer Language Benchmarks Game fannkuch-redux benchmark using AtomicInteger and multithreaded permutation flipping. | benchmark, fannkuch-redux, AtomicInteger, permutation, multithreading, array |
| `benchmark-game-fasta` | Computer Language Benchmarks Game fasta benchmark generating random DNA sequences using ArrayBlockingQueue and OutputStream. | benchmark, fasta, ArrayBlockingQueue, BlockingQueue, OutputStream, concurrency |
| `benchmark-game-k-nucleotide` | Computer Language Benchmarks Game k-nucleotide benchmark counting DNA sequence frequencies with concurrent tasks. | benchmark, k-nucleotide, concurrency, java.util.concurrent, ByteString, frequency |
| `benchmark-game-mandelbrot` | Computer Language Benchmarks Game mandelbrot benchmark computing the Mandelbrot set in parallel with AtomicInteger and CRC32 verification. | benchmark, mandelbrot, AtomicInteger, CRC32, concurrency, double |
| `benchmark-game-n-body` | Computer Language Benchmarks Game n-body gravitational simulation using double-precision floating-point arithmetic. | benchmark, n-body, simulation, double, floating-point, physics |
| `benchmark-game-pidigits` | Computer Language Benchmarks Game pidigits benchmark computing digits of pi using java.math.BigInteger. | benchmark, pidigits, pi, BigInteger, java.math.BigInteger |
| `benchmark-game-regex-redux` | Computer Language Benchmarks Game regex-redux benchmark performing regex matching and replacement using CompletableFuture. | benchmark, regex-redux, regex, CompletableFuture, List, Map |
| `benchmark-game-reverse-complement` | Computer Language Benchmarks Game reverse-complement benchmark computing DNA reverse complements with FileInputStream and parallel processing. | benchmark, reverse-complement, FileInputStream, LinkedList, concurrency, io |
| `benchmark-game-spectralnorm` | Computer Language Benchmarks Game spectral-norm benchmark computing matrix eigenvalue approximations with double arrays. | benchmark, spectralnorm, matrix, double, array, math |
| `big-decimal-1` | Exercise java.math.BigDecimal core methods including abs, add, byteValueExact, and compareTo. | BigDecimal, BigInteger, java.math.BigDecimal, abs, add, compareTo |
| `big-decimal-2` | Exercise additional java.math.BigDecimal operations starting with negate and related arithmetic/conversion methods. | BigDecimal, BigInteger, java.math.BigDecimal, negate, arithmetic |
| `big-decimal-3` | Exercise java.math.BigDecimal scaling and rounding operations with java.math.RoundingMode. | BigDecimal, RoundingMode, scale, rounding, java.math.BigDecimal |
| `big-decimal-4` | Test BigDecimal comparisons and tolerance checking. | BigDecimal, tolerance, comparison, double, java.math.BigDecimal |
| `big-decimal-5` | Compute digits of pi via the Chudnovsky algorithm using BigDecimal, BigInteger, MathContext, and RoundingMode. | BigDecimal, BigInteger, MathContext, RoundingMode, Chudnovsky, pi |
| `big-decimal-6` | Exercise high-precision java.math.BigDecimal arithmetic and rounding on large decimal numbers. | BigDecimal, BigInteger, RoundingMode, precision, arithmetic |
| `big-integer` | Exercise java.math.BigInteger arithmetic, conversions, and hex formatting. | BigInteger, java.math.BigInteger, hex, Long.toHexString, arithmetic |
| `big-integer-2` | Exercise extended java.math.BigInteger operations and hexadecimal formatting. | BigInteger, java.math.BigInteger, hex, Long.toHexString, arithmetic |
| `big-integer-3` | Exercise java.math.BigInteger modular arithmetic operations such as modInverse and modPow. | BigInteger, java.math.BigInteger, modular, arithmetic |
| `big-integer-hashcode` | Verify java.math.BigInteger.hashCode() consistency across a range of long values. | BigInteger, hashCode, long, java.math.BigInteger |
| `big-rational` | Exercise arbitrary-precision rational number arithmetic implemented with java.math.BigInteger (BigRational). | BigRational, BigInteger, rational, arithmetic, java.math.BigInteger |
| `bit-shifting-signed` | Test signed left (<<) and signed right (>>) bit-shifting operators on integers. | bit-shift, signed, shift, bitwise, int |
| `bit-shifting-unsigned` | Test unsigned right (>>>) bit-shifting operator on integers. | bit-shift, unsigned, shift, bitwise, int |
| `bitset` | Comprehensive test of java.util.BitSet constructors, properties, set, get, clear, flip, and bitwise operations. | BitSet, java.util.BitSet, bitwise, bit-manipulation |
| `blockchain` | Simulate a simple blockchain with proof-of-work hashing using Block, Helpers, SHA256lite, and Random. | blockchain, Block, SHA256lite, hash, Random |
| `blocking-queues-2-3-5` | Multithreaded solution to the 2-3-5 Hamming numbers problem using BlockingQueue and LinkedBlockingQueue. | BlockingQueue, LinkedBlockingQueue, concurrency, multithreading, queue, 2-3-5 |
| `blum-blum-shub` | Exercise the Blum-Blum-Shub pseudorandom number generator algorithm using java.math.BigInteger. | Blum-Blum-Shub, PRNG, random, BigInteger, java.math.BigInteger, crypto |
| `bohr-atom` | Compute Bohr model hydrogen atom energy levels and spectral transitions using floating-point math and ArrayList. | bohr, atom, hydrogen, physics, double, ArrayList, List |
| `boolean-1` | Exercise primitive boolean and java.lang.Boolean comparisons and operations. | boolean, Boolean, comparison, primitive |
| `boolean-2` | Test basic java.lang.Boolean value, parsing, and logical helper methods. | boolean, Boolean, logical, parseBoolean |
| `byte-1` | Test primitive byte and java.lang.Byte boundary values, conversions, and operations. | byte, Byte, MIN_VALUE, primitive, conversion |
| `cached-thread-pool` | Exercise Executors.newCachedThreadPool with Callable tasks and ExecutorCompletionService. | ExecutorService, ExecutorCompletionService, Callable, CompletionService, thread-pool, concurrency |
| `cast-to-number` | Test casting boxed numeric types (Byte, Double, Float, Integer, etc.) to java.lang.Number. | Number, cast, boxing, byte, double, float, int |
| `casting` | Exercise widening and narrowing primitive type casting in Java. | casting, cast, primitive, widening, narrowing |
| `catch-8-survivor` | Test catching repeated NumberFormatException instances across multiple try-catch blocks. | NumberFormatException, exception, try-catch, catch |
| `charset-encoding` | Exercise reading binary/text files with character set encodings via FileInputStream and InputStreamReader. | charset, encoding, FileInputStream, InputStreamReader, IOException, io |
| `checkcast` | Exercise CHECKCAST bytecode behavior with objects, arrays, Strings, and ArrayList. | checkcast, cast, array, ArrayList, String, bytecode |
| `checkedinputstream-1` | Compute a file checksum using java.util.zip.CheckedInputStream, CRC32, and FileInputStream. | CheckedInputStream, CRC32, FileInputStream, checksum, zip, io |
| `cmath-in-java-source` | Exercise complex number mathematics using a Java Complex class implementation. | Complex, complex-math, double, trigonometry, math |
| `crc` | Test checksum calculation with java.util.zip.Adler32, CRC32, and CRC32C. | CRC32, CRC32C, Adler32, checksum, java.util.zip |
| `crypto-3fish` | Exercise a pure-Java Threefish symmetric block cipher implementation with HexFormat verification. | Threefish, cipher, crypto, HexFormat, block-cipher, ThreefishCipher |
| `crypto-desi` | Exercise a pure-Java DES symmetric encryption algorithm implementation. | DES, cipher, encryption, decryption, crypto |
| `crypto-desi-reduced` | Exercise a reduced DES helper test verifying String array return values across method levels. | DES, array, String, crypto |
| `crypto-G-dh-1` | Test Diffie-Hellman key pair generation and key agreement using javax.crypto.KeyAgreement and KeyPairGenerator. | DiffieHellman, KeyAgreement, KeyPairGenerator, KeyPair, BigInteger, crypto |
| `crypto-G-digest-1` | Test java.security.MessageDigest across MD5, SHA-1, SHA-224, SHA-256, SHA-384, SHA-512, and SHA-512/224-256. | MessageDigest, MD5, SHA-1, SHA-256, SHA-512, hash, crypto |
| `crypto-G-digest-2` | Test java.security.MessageDigest algorithms with explicit java.security.Provider selection. | MessageDigest, Provider, MD5, SHA-256, SHA-512, crypto |
| `crypto-G-digest-service` | Query Security.getProviders() and exercise MessageDigest service lookup through the default security provider. | Security, Provider, MessageDigest, service, crypto |
| `crypto-G-elliptic-1` | Test Elliptic Curve (EC) key pair generation (secp521r1), ECDH key agreement, and ECDSA signing/verification. | EC, ECDH, secp521r1, KeyPairGenerator, Signature, ECGenParameterSpec, crypto |
| `crypto-G-elliptic-2` | Exercise Elliptic Curve Diffie-Hellman (ECDH) shared secret derivation combined with Cipher encryption. | ECDH, KeyAgreement, Cipher, SecretKey, SecretKeySpec, elliptic-curve, crypto |
| `crypto-G-kpg-basic` | Test KeyPairGenerator across RSA, EC, DSA, Ed25519, Ed448, X25519, and X448 algorithms and key sizes. | KeyPairGenerator, RSA, EC, DSA, Ed25519, Ed448, X25519, X448, crypto |
| `crypto-G-pbe-1` | Test password-based key derivation (PBKDF2WithHmacSHA256) with AES Cipher, SecureRandom, and Base64. | PBKDF2WithHmacSHA256, AES, Cipher, SecretKey, SecureRandom, Base64, PBE, crypto |
| `crypto-G-pbe-2` | Exercise PBECipher and PBKDF2 password-based encryption variants using javax.crypto and java.security. | PBE, PBKDF2, Cipher, javax.crypto, java.security, crypto |
| `crypto-G-pbe-files` | Encrypt a file to ciphertext and decrypt it back using PBE with streaming FileInputStream and FileOutputStream. | PBE, FileInputStream, FileOutputStream, file, encryption, decryption, crypto |
| `crypto-G-peek` | Inspect generated Diffie-Hellman/cryptographic keys and parameters using KeyPairGenerator and BigInteger. | KeyPairGenerator, KeyPair, Key, BigInteger, DiffieHellman, crypto |
| `crypto-G-rsa-basic` | Test basic 2048-bit RSA key pair generation and key specification/interface inspection via java.security. | RSA, KeyPairGenerator, BigInteger, java.security, crypto |
| `crypto-G-tls-one-way` | Exercise a one-way TLS/SSL connection to a remote host and inspect X509Certificate and handshake events. | TLS, SSL, X509Certificate, HandshakeCompletedListener, Certificate, crypto, network |
| `crypto-mindrot-snippet` | Exercise a BCrypt Base64 encoding and salt-handling snippet boiled down from Mindrot BCrypt. | BCrypt, Base64, salt, UnsupportedEncodingException, crypto |
| `crypto-mindrot-subset` | Exercise a subset of the Mindrot jBCrypt password hashing implementation. | BCrypt, hash, password, UnsupportedEncodingException, crypto |
| `crypto-mobile-5g-aka` | Simulate the 5G-AKA (Authentication and Key Agreement) mobile network security protocol. | 5G-AKA, authentication, key-agreement, Arrays, Random, crypto |
| `crypto-mobile-snow-v` | Exercise the SNOW-V high-speed stream cipher algorithm in pure Java. | SNOW-V, stream-cipher, cipher, Arrays, crypto |
| `crypto-paillier` | Exercise the Paillier probabilistic asymmetric homomorphic cryptosystem using BigInteger. | Paillier, homomorphic, BigInteger, public-key, crypto |
| `crypto-playfair` | Exercise the Playfair-Wheatstone digraph substitution cipher. | Playfair, cipher, substitution, crypto |
| `crypto-rsa-mini` | Exercise a minimal pure-Java RSA public/private key encryption and decryption implementation using BigInteger. | RSA, BigInteger, public-key, encryption, decryption, crypto |
| `crypto-rsa-unrandom` | Exercise deterministic (non-random) RSA key generation, encryption, and decryption with BigInteger. | RSA, BigInteger, key-generation, encryption, decryption, crypto |
| `crypto-salsa` | Exercise the Salsa20 stream cipher using 20 rounds and java.security.SecureRandom. | Salsa20, stream-cipher, SecureRandom, crypto |
| `crypto-sha3` | Exercise and benchmark pure-Java SHA-3 (Keccak/FIPS202) cryptographic hashing. | SHA-3, Keccak, FIPS202, hash, sponge, benchmark, crypto |
| `crypto-solitairgraphy` | Exercise Bruce Schneier Solitaire (Pontifex) deck-of-cards cipher. | SolitaireCipher, Deck, cipher, cards, crypto |
| `crypto-speck` | Exercise the Speck lightweight block cipher with HexFormat output verification. | Speck, block-cipher, HexFormat, crypto |
| `crypto-two-fish` | Exercise the Twofish 16-byte ECB-mode block cipher implementation. | Twofish, block-cipher, ECB, InvalidKeyException, crypto |
| `date-time` | Demonstrate and verify java.time LocalDateTime, ZonedDateTime, LocalDate, Instant, Duration, formatting, and time zone conversions. | java.time, LocalDateTime, ZonedDateTime, LocalDate, Instant, Duration, DayOfWeek |
| `db-sqlite` | Exercise SQLite database client operations via subordinate org.jacotest.dbclient and subprocess execution. | sqlite, database, dbclient, subprocess, sql |
| `dedupe-hacked` | Find duplicate files using file sizes and CRC-32 checksums across multiple helper classes. | dedupe, duplicate-files, CRC32, FileChecksum, FileSizer, io |
| `dsp-computations` | Several DSP computations. | DSP, time domain, frequency domain, statistics, fourier, FFT, Chebyshev, filter, neural network |
| `edigits` | Compute and verify the first 100 digits of Euler number e using java.math.BigInteger. | e, digits, BigInteger, math, java.math.BigInteger |
| `emission-line-spectra` | Process atomic emission line spectra from an element table using Discharge helper class. | spectra, emission-line, Discharge, physics, double |
| `emission-line-spectra-nofuncs` | Read and process atomic emission line spectra from a file using BufferedReader, FileReader, and StringTokenizer without helper classes. | spectra, emission-line, BufferedReader, FileReader, StringTokenizer, double, io |
| `enum-inside` | Exercise an enum (Color) declared inside a class. | enum, Color, inner-enum |
| `enum-outside` | Exercise an enum (Color) declared outside any class. | enum, Color, top-level-enum |
| `enum-simple` | Exercise basic enum declaration, constants, and operations. | enum, Color |
| `zeta-complex` | Compute the complex-valued zeta function over a range of complex input.. | zeta, zero, complex, Euler-Maclaurin, Basel Problem |
| `ex-catch-assertion-error` | Test throwing and catching java.lang.AssertionError triggered by a failing assert statement. | assert, AssertionError, exception, try-catch |
| `ex-catch-big-integer` | Test catching ArithmeticException when dividing a BigInteger by zero. | BigInteger, ArithmeticException, divide, exception, try-catch |
| `ex-catch-called-func-parseint` | Test catching NumberFormatException thrown by Integer.parseInt inside a called helper method. | Integer.parseInt, NumberFormatException, exception, try-catch, stack-unwinding |
| `ex-catch-idiv` | Test catching ArithmeticException from integer division by zero (IDIV) repeatedly in a loop. | idiv, ArithmeticException, division-by-zero, exception, try-catch, int |
| `ex-catch-multi-frame` | Test catching exceptions propagating across multiple call stack frames including ArithmeticException and IOException. | exception, multi-frame, stack-unwinding, ArithmeticException, IOException, try-catch |
| `ex-catch-null-ptr` | Test throwing and catching NullPointerException. | NullPointerException, exception, throw, try-catch |
| `ex-catch-parseint` | Test catching NumberFormatException from Integer.parseInt in a timed loop. | Integer.parseInt, NumberFormatException, exception, try-catch |
| `ex-catch-plus-jj` | Test catching NumberFormatException from a called function combined with jj helper utilities. | Integer.parseInt, NumberFormatException, jj, exception, try-catch |
| `ex-catch-user-ex` | Test throwing and catching a user-defined custom Exception subclass (MyException). | MyException, custom-exception, Exception, extends, throw, try-catch |
| `ex-finally` | Exercise try-catch-finally execution flow with NumberFormatException and Double parsing. | finally, try-catch-finally, NumberFormatException, Double, exception |
| `ex-finally-2` | Exercise try-catch-finally execution flow over repeated timed iterations. | finally, try-catch-finally, exception |
| `ex-multilevel` | Test multilevel/nested exception catching triggered by integer division by zero. | exception, multilevel, nested, ArithmeticException, try-catch |
| `extend-protected-init` | Demonstrate the ability to execute a protected <init> in the context of a subclass. | extends, protected, inheritance, visitFile, FileVisitResult |
| `fannkuch-mini` | Reduced version of the fannkuch-redux permutation-flipping benchmark using subordinate fannkuchmini class. | fannkuch, permutation, benchmark, array |
| `fft-fake` | Exercise timed loop execution modeled after SciMark2 FFT kernel using Stopwatch. | fft, Stopwatch, scimark2, timing, loop |
| `fft-simple` | Exercise Fast Fourier Transform (FFT) computations modeled after SciMark2 with Random data. | fft, scimark2, Random, Thread, double, math |
| `fft-stopwatch` | Exercise SciMark2 FFT kernel with FFT, Random, and Stopwatch helper classes. | fft, Stopwatch, Random, scimark2, double, math |
| `file-path-1` | Exercise java.nio.file.Path and Paths operations starting from user.home. | Path, Paths, java.nio.file, filesystem, io |
| `file-path-2` | Exercise cross-platform java.nio.file.Path and Paths resolution and separator handling. | Path, Paths, java.nio.file, separator, cross-platform, io |
| `file-path-posix-only` | Exercise POSIX-specific java.nio.file.Path and Paths behavior (skipped on Windows). | Path, Paths, java.nio.file, posix, filesystem, io |
| `file-path-windows-only` | Exercise Windows-specific java.nio.file.Path and Paths behavior (skipped on non-Windows). | Path, Paths, java.nio.file, windows, filesystem, io |
| `final-static` | Test static and final static primitive and array field declarations and access. | final, static, fields, byte, array |
| `fits` | Parse FITS (Flexible Image Transport System) astronomy file headers using FileInputStream. | FITS, FileInputStream, IOException, binary-file, header, io |
| `floor-div-mod-mix` | Test Math.floorDiv and Math.floorMod across mixed int and long dividend/divisor combinations. | floorDiv, floorMod, Math, int, long, division, modulo |
| `function-monitor-mix-1` | Test synchronization and invocation bytecodes (invokestatic, invokeinterface, invokespecial, invokevirtual, monitorenter, monitorexit, wait, notify, notifyAll). | synchronized, monitor, monitorenter, monitorexit, wait, notify, notifyAll, invokeinterface, invokespecial, invokevirtual, invokestatic |
| `function-monitor-mix-2` | Variant synchronization and invocation test covering invokestatic, invokeinterface, invokespecial, invokevirtual, monitorenter, monitorexit, wait, notify, and notifyAll. | synchronized, monitor, monitorenter, monitorexit, wait, notify, notifyAll, invokeinterface, invokespecial, invokevirtual, invokestatic |
| `function-parameters` | Test passing a functional interface (Operation) as a method parameter and executing it. | functional-interface, callback, parameter, Operation, interface |
| `function-synchronized-basic` | Multithreaded synchronized method stress test (non-static synchronized methods) with 64 threads. | synchronized, multithreading, Thread, concurrency, stress-test |
| `function-synchronized-caught` | Synchronized stress test exercising invokevirtual, invokeinterface, invokespecial, ACC_SYNCHRONIZED, and caught exceptions. | synchronized, ACC_SYNCHRONIZED, invokevirtual, invokeinterface, invokespecial, exception, concurrency |
| `function-synchronized-iface` | Synchronized stress test exercising ACC_SYNCHRONIZED methods invoked via interfaces and virtual dispatch. | synchronized, ACC_SYNCHRONIZED, invokeinterface, invokevirtual, invokespecial, interface, concurrency |
| `function-synchronized-static` | Multithreaded stress test exercising static synchronized methods with 64 threads. | synchronized, static, multithreading, Thread, concurrency, stress-test |
| `function-syncronized-multi-frame` | Test synchronized method monitor release when exceptions unwind across multiple stack frames. | synchronized, exception, multi-frame, stack-unwinding, invokevirtual, IOException |
| `guitar-string` | Simulate a flexible, slightly damped guitar string using N. Giordano physics model and GuitarString class. | guitar-string, physics, simulation, GuitarString, double, array |
| `harshad-niven` | Compute and verify Harshad (Niven) numbers divisible by the sum of their digits. | harshad, niven, digits, math, int, modulo |
| `hash-map-1` | Exercise basic java.util.HashMap put, get, remove, and iteration operations. | HashMap, java.util.HashMap, map, collection |
| `hash-map-2` | Test java.util.HashMap state queries and operations including isEmpty, put, get, containsKey, and removal. | HashMap, java.util.HashMap, isEmpty, map, collection |
| `hash-set` | Exercise java.util.HashSet add, contains, remove, and iteration operations. | HashSet, java.util.HashSet, set, collection |
| `hash-simply` | Exercise simple java.util.HashMap operations with Integer keys and String values. | HashMap, java.util.HashMap, Integer, String, map |
| `HELPERS` | Unit tests for the Jacotest HELPERS classes (Primes, Checkers, jj, jjSubProcessObject) including subprocess and exit paths. | HELPERS, Primes, Checkers, jj, jjSubProcessObject, subprocess, unit-test |
| `hex-decode-numeric` | Test decoding hexadecimal strings into numeric values using Integer.decode in a loop. | Integer.decode, hex, decode, int, loop, String |
| `hexxed` | Exercise java.util.HexFormat formatting, parsing, and bounds-checking exception cases. | HexFormat, java.util.HexFormat, formatHex, hex, byte, exception |
| `https-client-getter-1way` | Fetch a URL over HTTPS using java.net.http.HttpClient, HttpRequest, and HttpResponse. | https, HttpClient, HttpRequest, HttpResponse, URI, java.net.http, network |
| `https-client-server-1way` | Exercise HTTPS client-server communication using java.net.http and javax.net.ssl.SSLServerSocket. | https, ssl, tls, HttpClient, SSLServerSocket, SSLContext, test |
| `https-client-server-2way` | Exercise HTTPS client-server communication using mutual authentication. | https, ssl, tls, HttpClient, SSLServerSocket, SSLContext, test |
| `iface-lorentz` | Exercise interface constants and methods by computing relativistic Lorentz factor time dilation. | interface, implements, lorentz, relativity, double, physics |
| `iface-process-handle` | Exercise java.lang.ProcessHandle and ProcessHandle.Info interface methods for the current process. | ProcessHandle, ProcessHandle.Info, interface, process, system |
| `iface-with-default-func` | Exercise an interface with default methods implemented by BronzeClass and verified via assertions. | interface, default-method, assert, var, BronzeClass |
| `iinc-iadd-isub` | Test integer increment (IINC), addition (IADD), subtraction (ISUB), and overflow wrap-around behavior. | iinc, iadd, isub, int, overflow, Integer.MAX_VALUE, bytecode |
| `instanceof` | Exercise the instanceof operator on objects, arrays, Strings, and String arrays. | instanceof, type-check, array, Object, String, bytecode |
| `integer-1` | Exercise java.lang.Integer static utility methods, conversions, and comparisons. | Integer, int, byte, boolean, java.lang.Integer |
| `integer-2` | Exercise additional java.lang.Integer conversions and operations with int, short, and byte. | Integer, int, short, byte, java.lang.Integer |
| `integer-3` | Exercise java.lang.Integer boxing, valueOf, and instance methods. | Integer, Integer.valueOf, boxing, int, java.lang.Integer |
| `integer-long-1` | Exercise java.lang.Long operations, comparisons, and MIN_VALUE/MAX_VALUE edge cases. | Long, long, MAX_VALUE, MIN_VALUE, java.lang.Long |
| `integer-long-2` | Test java.lang.Long utility methods across a set of long boundary and sample values. | Long, long, java.lang.Long, conversion |
| `integer-short` | Exercise java.lang.Short comparisons, conversions, and utility methods. | Short, short, compare, java.lang.Short |
| `interface-01_DirectInterfaceDefault` | Test invoking a direct interface default method (I01.greet) on an implementing class (C01). | interface, default-method, invokeinterface, I01, C01 |
| `interface-02_ObjectMethod` | Test calling a java.lang.Object method (toString) through an interface reference (I02). | interface, Object, toString, invokeinterface, I02, C02 |
| `interface-03_MaximallySpecificSuperinterface` | Test method resolution selecting the maximally specific superinterface default method (I03A, I03B, C03). | interface, superinterface, default-method, resolution, maximally-specific |
| `interface-04_SuperinterfaceAbstract` | Test abstract method resolution through a superinterface/subinterface hierarchy (I04Super, I04Sub, C04). | interface, superinterface, abstract, method-resolution |
| `interface-05_ImplementingClassOverride` | Test an implementing class (C05) overriding an interface default method (I05). | interface, default-method, override, implements |
| `interface-06_SuperclassImplements` | Test method resolution when a superclass (SuperBase) implements an interface method for a subclass (C06). | interface, superclass, inheritance, implements, SuperBase |
| `interface-07_ConflictingDefaults` | Test resolving conflicting default methods from two interfaces (I07A, I07B) in implementing class C07. | interface, default-method, conflict, resolution, super |
| `interface-08_PrivateStaticMethods` | Test private and static methods in interfaces (I08) invoked alongside implementing class C08. | interface, private-method, static-method, I08, C08 |
| `interface-09_DiamondHierarchy` | Test method resolution in a diamond interface inheritance hierarchy (I09Top, I09Left, I09Right, C09). | interface, diamond-hierarchy, inheritance, default-method, resolution |
| `interface-10-Invokeinterface` | Test INVOKEINTERFACE bytecode dispatch on interface methods with C08 and I08. | interface, invokeinterface, bytecode, I08, C08 |
| `interface-11-private-try-catch` | Test private interface methods containing try-catch exception handling in I08 and C08. | interface, private-method, try-catch, exception, I08, C08 |
| `invoke-dynamic-concat-simple` | Test simple String concatenation compiled to INVOKEDYNAMIC (StringConcatFactory). | invokedynamic, String, concat, StringConcatFactory, bytecode |
| `invoke-dynamic-concats` | Exercise a variety of INVOKEDYNAMIC String concatenation patterns and types. | invokedynamic, String, concat, StringConcatFactory, bytecode |
| `invoke-dynamic-generic-class` | Exercise INVOKEDYNAMIC with generic classes and @FunctionalInterface factory interfaces (BoxMaker, PairMaker). | invokedynamic, generics, FunctionalInterface, lambda, method-reference |
| `invoke-dynamic-lambdas` | Exercise INVOKEDYNAMIC lambda expressions including zero-capture and capturing lambdas. | invokedynamic, lambda, FunctionalInterface, closure, bytecode |
| `invoke-dynamic-methref-basic` | Exercise INVOKEDYNAMIC method references using custom functional interfaces. | invokedynamic, method-reference, FunctionalInterface, bytecode |
| `invoke-dynamic-methref-diversity-1` | Exercise diverse INVOKEDYNAMIC method reference bootstrap shapes without java.util classes. | invokedynamic, method-reference, bootstrap, FunctionalInterface, bytecode |
| `invoke-dynamic-methref-diversity-2` | Exercise extreme diversity of INVOKEDYNAMIC method reference shapes including loops and arrays. | invokedynamic, method-reference, bootstrap, array, loop, bytecode |
| `invoke-dynamic-methref-high-arity` | Exercise high-arity INVOKEDYNAMIC method references and functional interfaces (TriIntFunction, TriStrFunction, etc.). | invokedynamic, method-reference, FunctionalInterface, high-arity, bytecode |
| `io-buffer-bytearray` | Test BufferedInputStream, BufferedOutputStream, ByteArrayInputStream, and ByteArrayOutputStream I/O. | BufferedInputStream, BufferedOutputStream, ByteArrayInputStream, ByteArrayOutputStream, java.io, io |
| `io-file-create-delete` | Test creating, checking, and deleting a file using java.io.File. | File, create, delete, java.io.File, IOException, io |
| `io-fileinputstream` | Exercise java.io.FileInputStream reading binary/text data from a file. | FileInputStream, File, java.io, IOException, io |
| `io-fileoutputstream` | Exercise writing and reading files using FileOutputStream and FileInputStream. | FileOutputStream, FileInputStream, File, java.io, io |
| `io-filewriter` | Exercise writing and reading character data using FileWriter, FileInputStream, and InputStreamReader. | FileWriter, InputStreamReader, FileInputStream, File, java.io, io |
| `io-outputstream-subclassed` | Test subclassing java.io.OutputStream and writing through a wrapped FileOutputStream. | OutputStream, FileOutputStream, FileInputStream, subclass, java.io, io |
| `io-outputstreamwriter` | Exercise writing and reading character streams using OutputStreamWriter, FileOutputStream, and InputStreamReader. | OutputStreamWriter, FileOutputStream, InputStreamReader, FileInputStream, java.io, io |
| `JACOBIN-0161-0229-classes` | Exercise subclassing a class from a separate source file (Insider extends Outsider) and accessing inherited fields and methods. | class, extends, subclass, inheritance, static-class, Outsider, Insider |
| `JACOBIN-0161-instantiate-class` | Test instantiation of a class (Library) residing in a separate source file. | class, instantiation, Library, new |
| `JACOBIN-0217-multidim-2d` | Test creation and element access of 2D multidimensional arrays of type int, float, and double. | array, multidimensional, 2D, int, float, double |
| `JACOBIN-0217-multidim-3d` | Test creation and element access of 2D and 3D multidimensional arrays of type int, float, double, and String. | array, multidimensional, 2D, 3D, int, float, double, String |
| `JACOBIN-0227-string-array` | Test setting, getting, and checking lengths of String and int arrays. | array, String, int, length |
| `JACOBIN-0231-stats` | Test basic statistical functions and a square root algorithm using helper classes in separate source files. | stats, statistics, sqrt, Helpers, Library, array |
| `JACOBIN-0234-0240-0241-array-length` | Verify array length reporting and comparison across different array types. | array, length, arraylength |
| `JACOBIN-0236-bitwise` | Exercise integer bitwise and arithmetic operations. | bitwise, integer, int, arithmetic, operators |
| `JACOBIN-0236-minus-signs` | Test unary and binary minus signs and negative values in integer operations. | minus, negation, negative, int, arithmetic |
| `JACOBIN-0237-nil-printlns` | Verify calling System.out.println() with no arguments. | System.out.println, println, stdout, void |
| `JACOBIN-0251-array-type-perf` | Measure element assignment performance across different array types over repeated loops. | array, performance, loop, assignment, benchmark |
| `JACOBIN-0263-gc` | Exercise byte array allocation and assignment under garbage collection pressure and check timing percentage. | gc, garbage-collection, byte, array, allocation, performance |
| `JACOBIN-0279-simple-switch` | Exercise a simple switch statement with an integer selector inside a for loop. | switch, case, int, loop, control-flow |
| `JACOBIN-0281-get-property` | Test retrieving system properties via System.getProperty and handling null or empty values. | System.getProperty, properties, system-property |
| `JACOBIN-0288-aastore-field-type` | Verify AASTORE bytecode handling when storing a String into a 2D String array. | aastore, array, 2D, String, String.valueOf, bytecode |
| `JACOBIN-0290-string-length` | Test String length calculation and printing integer and String results. | String, length, println |
| `JACOBIN-0293-drem` | Exercise the DREM floating-point remainder operation on double values in a loop. | drem, double, remainder, modulo, floating-point, bytecode |
| `JACOBIN-0310-vector-survivor` | Exercise java.util.Vector creation, capacity growth, and element addition with Integer values. | Vector, Integer, collection, java.util.Vector |
| `JACOBIN-0311-for-loop-G-pop` | Run a for loop calling Math.random and Math.cos to exercise loop execution and stack management. | loop, for, Math.random, Math.cos, double, stack |
| `JACOBIN-0312-FCMPG` | Exercise floating-point comparison (FCMPG) using float subtraction and conditional comparison. | fcmpg, float, comparison, floating-point, bytecode |
| `JACOBIN-0314-java-lang-math` | Exercise trigonometric and mathematical functions in java.lang.Math. | Math, java.lang.Math, trigonometry, double, floating-point |
| `JACOBIN-0314-java-lang-strictmath` | Exercise trigonometric and mathematical functions in java.lang.StrictMath. | StrictMath, java.lang.StrictMath, trigonometry, double, floating-point |
| `JACOBIN-0314-loop-survival` | Exercise repeated loop execution with double mathematical computations. | loop, Math, double, floating-point |
| `JACOBIN-0319-println-object` | Test printing Object instances with System.out.println. | println, Object, System.out.println, toString |
| `JACOBIN-0322-default-locale` | Exercise java.util.Locale creation via Locale.of and default locale operations. | Locale, java.util.Locale, Locale.of, default-locale |
| `JACOBIN-0325-super-1` | Exercise single-level superclass inheritance and method invocation via Model class. | super, superclass, inheritance, Model, extends |
| `JACOBIN-0325-super-2` | Exercise two levels of superclass inheritance (not counting Object) via Model class. | super, superclass, inheritance, multi-level, Model, extends |
| `JACOBIN-0329-nonfinals` | Test static non-final primitive fields (int, short, long, float, double, char, byte). | static, non-final, fields, int, short, long, float, double, char, byte |
| `JACOBIN-0337-static-inits` | Exercise static initializers, instance initializer blocks, forward references, and anonymous classes. | static, initializer, instance-initializer, anonymous-class, forward-reference |
| `JACOBIN-0369-simplified-0290` | Verify String.getBytes() conversion on a literal String. | String, getBytes, byte, array |
| `JACOBIN-0386-0387-strings-again` | Exercise repeated String and byte array comparisons over a loop. | String, byte, array, loop, comparison |
| `JACOBIN-0393-pot-pourri` | Exercise formatted output using printf/String.format with mixed String, byte, double, float, int, long, and short specifiers. | printf, format, String, byte, double, float, int, long, short |
| `JACOBIN-0393-two-strings` | Test System.out.printf using String variables as format strings with multiple arguments. | printf, format, String, double |
| `JACOBIN-0433-HexFormat` | Exercise java.util.HexFormat with delimiter configuration and hex formatting/parsing. | HexFormat, java.util.HexFormat, hex, delimiter, byte |
| `JACOBIN-0434-short-value` | Test narrowing primitive casts from int to byte, char, and short and printing formatted values. | short, byte, char, int, cast, narrowing, printf |
| `JACOBIN-0435-format-int-as-hex` | Test formatting long and int values as zero-padded hexadecimal strings via Long.toHexString. | Long.toHexString, hex, long, int, String, formatting |
| `JACOBIN-0476-arraycopy` | Exercise System.arraycopy on integer arrays. | arraycopy, System.arraycopy, int, array |
| `JACOBIN-0587-statics-survival` | Test survival and access of static fields across subordinate classes sub1 and sub2. | static, fields, sub1, sub2, class |
| `JACOBIN-0760-submethod` | Test invoking a method on a nested object field initialized inside a separate MotherClass. | MotherClass, submethod, object, field, method-invocation |
| `JACOBIN-0800-two-crashes` | Regression test exercising object instantiation and method calls on helper classes (Subbie1) that previously triggered crashes. | Subbie1, crash, regression, instantiation, method |
| `JACOBIN-0900-nosync-run` | Exercise running multiple MyThread instances concurrently without synchronization. | Thread, concurrency, multithreading, unsynchronized, MyThread |
| `JACOBIN-0900-sync-run` | Exercise running multiple MyThread instances concurrently with synchronization. | Thread, concurrency, multithreading, synchronized, MyThread |
| `jar-execute-1` | Test executing a JAR archive importing and instantiating a subordinate Calculator class. | jar, Calculator, BufferedReader, InputStreamReader, execution |
| `jar-execute-2` | Test executing a JAR archive using a packaged Calculator class (middle.calculator.Calculator). | jar, package, Calculator, execution |
| `jar-execute-3` | Test executing with classes (Calculator1, Calculator2) loaded from multiple separate JAR files. | jar, classpath, package, Calculator1, Calculator2, execution |
| `jar-library-1` | Test importing and instantiating Calculator from a JAR library. | jar, library, Calculator, classpath |
| `jar-zip-1` | Test loading Calculator1 from a JAR file and Calculator2 from a ZIP archive on the classpath. | jar, zip, classpath, Calculator1, Calculator2 |
| `jar-zip-2` | Test loading and invoking 8 packaged Calculator classes distributed across JAR and ZIP archives. | jar, zip, classpath, Calculator, package |
| `jar-zip-3` | Test loading and executing 8 packaged Calculator classes from JAR and ZIP archives. | jar, zip, classpath, Calculator, package |
| `java-21-enhancements` | Exercise Java 21 LTS features including Record Patterns (JEP 440), pattern matching, sequenced collections, and KEM/crypto APIs. | java21, record-patterns, JEP-440, KeyPairGenerator, pattern-matching |
| `java-javap` | Implement and exercise a Java-based classfile disassembler/inspector (javap) analyzing compiled class bytes. | javap, classfile, bytecode, Files, Paths, ArrayList |
| `java-logging` | Exercise java.util.logging with Logger, ConsoleHandler, FileHandler, custom MyFilter, and custom MyFormatter. | logging, Logger, ConsoleHandler, FileHandler, Filter, Formatter, java.util.logging |
| `java-logging-basic` | Exercise basic java.util.logging.Logger and Level message logging. | logging, Logger, Level, java.util.logging |
| `java17-enhancements` | Exercise Java 17 features including RandomGenerator, RandomGeneratorFactory, IntStream, and InstantSource. | java17, RandomGenerator, RandomGeneratorFactory, IntStream, Arrays |
| `jj-field-static` | Test accessing static final primitive and reference fields using Jacotest jj helpers. | jj, static, final, fields, boolean, byte |
| `jj-field-static-2` | Test accessing static final array and String fields using Jacotest jj helpers. | jj, static, final, fields, array, String, byte, int |
| `jj-subprocess-1` | Exercise spawning and inspecting child subprocesses using jjSubProcessObject. | jj, jjSubProcessObject, subprocess, process, java.io |
| `kalman-filtering` | Exercise Kalman filter state estimation using Matrix, KalmanFilter, Helpers, and Random classes. | KalmanFilter, Matrix, filtering, linear-algebra, double, math |
| `lagrange-points` | Compute gravitational Lagrange points for Earth and Mars with respect to the Sun using double-precision math. | lagrange, astronomy, physics, double, math |
| `lambdas-maps` | Exercise Java lambda expressions with custom functional interfaces (Sayable, Addable) and collections. | lambda, interface, collection, java.util, functional |
| `leibniz-big-decimal` | Approximate pi using the Leibniz series with java.math.BigDecimal and RoundingMode. | Leibniz, pi, BigDecimal, RoundingMode, series, math |
| `leibniz-double` | Approximate pi using the Leibniz series with primitive double arithmetic over 10 million iterations. | Leibniz, pi, double, loop, var, series, math |
| `linked-list-1` | Exercise basic java.util.LinkedList operations (add, get, remove, iteration). | LinkedList, java.util.LinkedList, list, collection |
| `linked-list-2` | Exercise extended java.util.LinkedList operations on String elements. | LinkedList, java.util.LinkedList, String, list, collection |
| `list-linked-list-hybrid` | Exercise List and LinkedList holding Tuple objects parsed with StringTokenizer (reduced from two-pass). | List, LinkedList, StringTokenizer, Tuple, collection |
| `long-summary-statistics` | Exercise java.util.LongSummaryStatistics accept, count, sum, min, max, average, and combine operations. | LongSummaryStatistics, java.util.LongSummaryStatistics, statistics, long |
| `magic-square` | Construct and validate odd-order magic squares using 2D int arrays. | magic-square, 2D-array, matrix, int, math |
| `math-context` | Exercise java.math.MathContext precision and all java.math.RoundingMode values with BigDecimal. | MathContext, RoundingMode, BigDecimal, java.math, precision, rounding |
| `math-in-java-source` | Exercise pure-Java math functions implemented in subordinate MathLite class. | MathLite, math, double, floating-point |
| `merkletrees` | Construct and verify binary Merkle trees recursively. | merkle-tree, tree, recursion, var, hash |
| `mersenne-primes` | Run the Lucas–Lehmer Test (LTT) on a range of numbers, picking out the Mersenne prime numbers. | Lucas–Lehmer, LTT, Mersenne, prime, math |
| `miller-rabin-test` | Exercise the Miller-Rabin probabilistic primality test using BigInteger and Random. | Miller-Rabin, primality, prime, BigInteger, Random, math |
| `natives-double` | Exercise Double native bit-conversion methods (doubleToLongBits, doubleToRawLongBits, longBitsToDouble). | Double, double, long, native, bits, floating-point |
| `natives-float` | Exercise Float native bit-conversion methods (floatToIntBits, floatToRawIntBits, intBitsToFloat). | Float, float, int, native, bits, floating-point |
| `nbody-lite-labels` | Lite version of the n-body gravitational simulation (SSbodies) with labeled output records. | n-body, SSbodies, simulation, physics, double |
| `nbody-lite-nolabels` | Lite version of the n-body gravitational simulation (SSbodies) without labels on output records. | n-body, SSbodies, simulation, physics, double |
| `nio-charset` | Exercise java.nio.charset.Charset, CharsetDecoder, ByteBuffer, and CharBuffer encoding/decoding. | Charset, CharsetDecoder, ByteBuffer, CharBuffer, java.nio, encoding |
| `nth-root` | Compute the nth root of integers iteratively within a floating-point error tolerance. | nth-root, root, double, math, iteration |
| `numbers-chars-strings` | Test member functions of Character, Double, Integer, and String via subordinate Proc* classes. | Character, Double, Integer, String, ProcCharacter, ProcDouble, ProcInteger, ProcString |
| `packaging-1` | Test importing and using a class from a single-level package (pkgcalc.Calculator). | package, import, pkgcalc, Calculator |
| `packaging-2` | Test importing and using a class from a nested package (middle.pkgcalc.Calculator). | package, import, middle.pkgcalc, Calculator |
| `parse-int` | Test Integer.parseInt across multiple radices, valid inputs, and expected NumberFormatException cases. | Integer.parseInt, radix, NumberFormatException, int, String |
| `perf-base-instantiate` | Benchmark repeated instantiation of java.io stream classes (ByteArrayInputStream, ByteArrayOutputStream, BufferedInputStream, BufferedOutputStream). | performance, instantiation, ByteArrayInputStream, ByteArrayOutputStream, BufferedInputStream, BufferedOutputStream, io |
| `pi-digits-bbp` | Compute digits of pi using the Bailey-Borwein-Plouffe (BBP) formula with BigDecimal and RoundingMode. | pi, BBP, BigDecimal, RoundingMode, math |
| `print-objects-linked-lists` | Test printing LinkedList collections containing CustomObject and BigInteger elements. | LinkedList, BigInteger, CustomObject, println, toString |
| `process-handle` | Exercise java.lang.ProcessHandle.current() and ProcessHandle.Info process metadata inspection. | ProcessHandle, ProcessHandle.Info, process, system |
| `properties` | Exercise java.util.Properties key-value storage, retrieval, defaults, and iteration. | Properties, java.util.Properties, key-value, map |
| `random-1` | Exercise java.util.Random seeded pseudorandom generation (nextInt, nextBytes, etc.). | Random, java.util.Random, seed, PRNG |
| `rational-polynomial` | Exercise rational polynomial arithmetic using BigRational and BigInteger. | BigRational, BigInteger, polynomial, rational, math |
| `record-1` | Exercise Java record declarations with explicit toString, equals, and hashCode overrides. | record, java.lang.Record, toString, equals, hashCode |
| `recursion` | Exercise recursive method calls by computing factorials with long values. | recursion, factorial, long, stack |
| `regex-1` | Exercise java.util.regex Pattern, Matcher, MatchResult, and PatternSyntaxException. | regex, Pattern, Matcher, MatchResult, PatternSyntaxException, java.util.regex |
| `rounding-mode-1` | Exercise java.math.BigDecimal division with java.math.RoundingMode values. | RoundingMode, BigDecimal, rounding, division, java.math |
| `rounding-mode-2` | Test java.math.BigDecimal division and rounding across multiple dividend/divisor/scale trials. | RoundingMode, BigDecimal, rounding, scale, division |
| `salesman` | Solve the Travelling Salesman Problem (TSP) using Java collections and graph traversal. | TSP, travelling-salesman, graph, algorithm, java.util |
| `satellite-gps` | Compute relativistic clock time differences between an orbiting GPS satellite and an Earth ground receiver. | GPS, satellite, relativity, physics, double, math |
| `scimark2` | Run the SciMark2 numerical benchmark suite covering FFT, Monte Carlo, sparse matrix, Jacobi SOR, and dense LU factorization. | scimark2, benchmark, FFT, MonteCarlo, Jacobi, LU, matrix, double |
| `scimark2-LU-only` | Isolated LU matrix factorization kernel extracted from SciMark2 using LU, Singleton, and Stopwatch. | scimark2, LU, matrix, Stopwatch, Singleton, double, regression |
| `secure-random` | Exercise java.security.SecureRandom byte generation, Provider inspection, and HexFormat output. | SecureRandom, Provider, HexFormat, java.security, random, crypto |
| `security-provider-1` | Exercise java.security Provider registration and service queries. | Provider, Security, java.security, service, crypto |
| `security-provider-2` | Exercise additional java.security Provider lookups and metadata checks. | Provider, Security, java.security, crypto |
| `shannon-entropy` | Compute Shannon information entropy of strings using HashMap, Map, and Math.log. | shannon-entropy, entropy, HashMap, Map, Math, double, String |
| `sieve` | Compute prime numbers using the Sieve of Eratosthenes algorithm with ArrayList. | sieve, prime, Eratosthenes, ArrayList, math |
| `sockets` | Exercise TCP client-server socket communication using ServerSocket, SocketServer, and SocketClient. | socket, ServerSocket, SocketClient, SocketServer, TCP, network, IOException |
| `specrel` | Perform special relativity physics calculations using subordinate Formulae class. | relativity, special-relativity, Formulae, physics, double |
| `stack-walk` | Walk and verify Thread.currentThread().getStackTrace() StackTraceElement frames across 3 call levels. | StackTraceElement, Thread, stack-trace, stack-walk |
| `stat-distros` | Exercise statistical random probability distributions implemented in subordinate StdRandom class. | StdRandom, statistics, probability, distribution, random, double |
| `stress-double` | Stress-test double-precision floating-point arithmetic over 500,000 iterations with exact sum verification. | stress-test, double, floating-point, arithmetic, loop |
| `stress-int-arith` | Stress-test integer arithmetic operations over 1,000,000 iterations with exact sum verification. | stress-test, int, arithmetic, loop |
| `stress-int-iadd` | Stress-test integer addition (IADD) over 10,000,000 iterations with exact sum verification. | stress-test, iadd, int, arithmetic, loop, bytecode |
| `stress-opstack` | Stress-test JVM operand stack manipulation with static/instance long fields and method calls. | stress-test, opstack, operand-stack, long, fields, loop |
| `string-formatter-basic` | Test String.format / Formatter with primitive types (boolean, double, int, etc.). | String.format, Formatter, formatting, boolean, double, String |
| `string-formatter-biggies` | Test String.format / Formatter with BigDecimal and BigInteger values. | String.format, Formatter, BigDecimal, BigInteger, formatting |
| `string-formatter-other-objects` | Test String.format / Formatter with boxed wrapper objects (Boolean, Byte, Character, etc.). | String.format, Formatter, Boolean, Byte, Character, boxing, formatting |
| `string-hasher` | Verify String.hashCode() consistency across string representations of long values. | String, hashCode, String.valueOf, long |
| `stringbuffer-append` | Test StringBuffer.append operations across multiple argument types. | StringBuffer, append, String |
| `stringbuffer-delete` | Test StringBuffer.delete and deleteCharAt operations. | StringBuffer, delete, deleteCharAt, String |
| `stringbuffer-dynamic` | Test StringBuffer dynamic capacity growth, ensureCapacity, and length behavior. | StringBuffer, capacity, dynamic, length, String |
| `stringbuffer-insert` | Test StringBuffer.insert operations across offsets and types. | StringBuffer, insert, capacity, String |
| `stringbuffer-misc` | Test miscellaneous StringBuffer methods including char array operations, reverse, and substring. | StringBuffer, char, array, String |
| `stringbuffer-perf` | Benchmark StringBuffer vs StringBuilder performance over repeated string manipulation loops. | StringBuffer, StringBuilder, performance, benchmark, loop |
| `stringbuffer-replace` | Test StringBuffer.replace operations on substrings. | StringBuffer, replace, String |
| `stringbuilder-append` | Test StringBuilder.append operations across multiple argument types. | StringBuilder, append, String |
| `stringbuilder-delete` | Test StringBuilder.delete and deleteCharAt operations. | StringBuilder, delete, deleteCharAt, String |
| `stringbuilder-dynamic` | Test StringBuilder dynamic capacity growth, ensureCapacity, and length behavior. | StringBuilder, capacity, dynamic, length, String |
| `stringbuilder-insert` | Test StringBuilder.insert operations across offsets and types. | StringBuilder, insert, capacity, String |
| `stringbuilder-misc` | Test miscellaneous StringBuilder methods including char array operations, reverse, and substring. | StringBuilder, char, array, String |
| `stringbuilder-replace` | Test StringBuilder.replace operations on substrings. | StringBuilder, replace, String |
| `stringer-1` | Exercise String manipulation and member functions (Part 1). | String, manipulation, methods |
| `stringer-2` | Exercise String manipulation and member functions (Part 2) using Helpers class. | String, manipulation, methods, Helpers |
| `stringer-3` | Exercise String manipulation and member functions (Part 3). | String, manipulation, methods |
| `stringer-4` | Exercise String manipulation and member functions (Part 4). | String, manipulation, methods |
| `stringer-5` | Exercise String manipulation and member functions (Part 5). | String, manipulation, methods |
| `stringer-valueof` | Test String.valueOf overloads for primitive types, char arrays, and objects. | String.valueOf, String, byte, char, array |
| `stringtokenizer` | Exercise java.util.StringTokenizer tokenizing strings with default and custom delimiters. | StringTokenizer, java.util.StringTokenizer, tokenize, delimiter, String |
| `switcheroo` | Exercise JVM TABLESWITCH and LOOKUPSWITCH bytecodes across compact and sparse switch statements. | switch, tableswitch, lookupswitch, bytecode, control-flow |
| `switcheroo-2` | Exercise modern multi-label switch case syntax (case 1, 2, 3). | switch, case, multi-label, control-flow |
| `system-arraycopy` | Comprehensive test of System.arraycopy across primitive 1D arrays (NEWARRAY), multidimensional arrays, and object arrays. | System.arraycopy, arraycopy, Arrays, array, newarray |
| `system-get-properties` | Test System.getProperties() and java.util.Properties retrieval of JVM system properties. | System.getProperties, Properties, java.util.Properties, system-property |
| `taylor-series` | Compute symbolic Taylor series expansions using subordinate BigRational and RationalPolynomial classes. | taylor-series, BigRational, RationalPolynomial, polynomial, math |
| `taylor-series-2` | Compute Taylor series approximations for e^x, sin(x), cos(x), and related functions. | taylor-series, exp, sin, cos, math, double |
| `threading-1` | Exercise basic Thread subclassing (Worker extends Thread) with shared lock synchronization. | Thread, Worker, synchronized, lock, multithreading |
| `threading-16` | Exercise 16 concurrent Worker threads with sleep, join/timeout, and synchronized proof array updates. | Thread, multithreading, concurrency, synchronized, sleep |
| `threading-2` | Test Thread.clone() throwing CloneNotSupportedException and Thread subclass behavior. | Thread, clone, CloneNotSupportedException, exception, multithreading |
| `threading-3` | Exercise ThreadGroup and multiple Worker threads with shared lock synchronization. | Thread, ThreadGroup, Worker, synchronized, lock, multithreading |
| `threading-3-mini` | Reduced version of threading-3 exercising ThreadGroup and Worker threads with a shared lock. | Thread, ThreadGroup, Worker, synchronized, lock, multithreading |
| `threading-jacobin-831-1` | Regression test for JACOBIN-831 creating and running a Thread with an anonymous Runnable. | Thread, Runnable, anonymous-class, regression, multithreading |
| `threading-nested-locks` | Exercise 8 concurrent threads acquiring nested synchronized locks. | Thread, synchronized, nested-locks, monitor, concurrency |
| `threading-runnable` | Exercise multithreading via classes implementing java.lang.Runnable (CounterTask). | Thread, Runnable, implements, multithreading, concurrency |
| `threading-runnable-mini` | Reduced extract of threading-runnable exercising CounterTask implementing Runnable. | Thread, Runnable, implements, multithreading |
| `threading-static-ticker` | Exercise 64 concurrent threads incrementing a shared static counter protected by a static lock. | Thread, static, synchronized, lock, concurrency, multithreading |
| `time-dilation` | Compute relativistic time dilation across a table of velocities using BigDecimal, MathContext, and RoundingMode. | time-dilation, relativity, BigDecimal, MathContext, RoundingMode, physics |
| `time-duration` | Exercise java.time.Duration factory methods, arithmetic, parsing, and DateTimeException/DateTimeParseException handling. | Duration, java.time, DateTimeException, DateTimeParseException, time |
| `two-pass` | Exercise a two-pass assembler implementation via subordinate TwoPassAssembler class. | assembler, TwoPassAssembler, two-pass, parsing |
| `two-pass-tokenize` | Exercise operand tokenization using LinkedList and StringTokenizer extracted from two-pass assembler. | StringTokenizer, LinkedList, tokenize, assembler |
| `tx-student-topzips` | Read and analyze Texas student ZIP code data from a file using FileInputStream, InputStreamReader, and BufferedReader. | BufferedReader, FileInputStream, InputStreamReader, IOException, data-processing, io |
| `vector-deep-copy` | Test deep copying of 2D int matrices/arrays and verifying element independence. | deep-copy, 2D-array, matrix, int, array |
| `vector-rm-elem` | Test adding, summing, and removing elements from java.util.Vector<Long>. | Vector, java.util.Vector, Long, remove, collection |
| `vector-survivor-2` | Test java.util.Vector<String> constructors, capacity, element access, and modification methods. | Vector, java.util.Vector, String, collection |
| `vectors` | Comprehensive exercise of java.util.Vector API methods based on OpenJDK specifications. | Vector, java.util.Vector, collection, list |
| `walker` | Walk a filesystem directory tree using java.nio.file.Files, Path, Paths, and subordinate SFV FileVisitor. | Files, Path, Paths, FileVisitor, SFV, java.nio.file, directory-walk |
| `warp-speed` | Compute relativistic/warp-speed astronomical travel times using double-precision constants (C, AU). | warp-speed, physics, astronomy, double, math |
| `wide` | Exercise the JVM WIDE bytecode prefix with many local variables (over 255 local variable slots). | wide, bytecode, local-variables, int |
| `zip-output` | Exercise java.util.zip.ZipOutputStream creating and verifying ZIP archives in memory and on disk. | ZipOutputStream, ByteArrayOutputStream, ByteArrayInputStream, File, zip, io |
| `zippy` | Read and print all entries from a ZIP archive using FileInputStream and java.util.zip.ZipInputStream. | ZipInputStream, ZipEntry, FileInputStream, Path, zip, io |
| `zippy-2` | Exercise extended java.util.zip.ZipInputStream and ZipEntry API surface with ByteArrayOutputStream and StandardCharsets. | ZipInputStream, ZipEntry, ByteArrayOutputStream, StandardCharsets, zip, io |
