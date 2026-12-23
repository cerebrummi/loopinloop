# LilaDecimal

Experimental unsigned 96-bit integer for LILA. The numerical value is unsigned(high) * 2^32 + unsigned(low). Every bit pattern is valid. Arithmetic rejects overflow and underflow rather than wrapping. Raw field payload is 12 bytes; Java object overhead is additional.

Addition, subtraction, comparison and modulo up to 2^32 use native arithmetic. Larger moduli, multiplication, division, square root and decimal conversion use BigInteger. No performance advantage is claimed yet. Java 21 or later is required.

Check out the lilablox branch and run LILADECIMAL.cmd on Windows, or run `javac -d out-liladecimal src/LilaDecimal.java src/LilaDecimalTest.java` followed by `java -cp out-liladecimal LilaDecimalTest`.

The deterministic test suite compares arithmetic against BigInteger and checks bit boundaries, overflow, underflow and unsigned modulo. This prototype does not modify LilaLong or FaltRad. Primorial conversion and benchmarks are not included.
