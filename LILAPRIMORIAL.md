# LilaPrimorial

Experimental immutable mixed-radix representation of unsigned 96-bit addresses. Radices are 6, 5, 7, 11, ..., 79. The final radix provides sufficient capacity; values above 2^96-1 are rejected. Each digit occupies one byte, plus Java array and object overhead.

Addition and subtraction use native digit carries and borrows. Wheel-prime modulo uses only the relevant lower digits, evaluated by Horner reduction. Other moduli, multiplication, division and conversion currently delegate to LilaDecimal or BigInteger. No speed advantage is claimed.

Run LILAPRIMORIAL.cmd with JAVA_HOME pointing to a JDK (Java 21+). Tests compare 100,000 deterministic random cases against BigInteger, including lossless conversion, arithmetic and wheel-prime modulo. FaltRad integration and benchmarks are not included.
