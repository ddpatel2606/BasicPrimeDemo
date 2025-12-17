package com.example.basicprime.data.prime

/**
 * Checks if the integer is a prime number.
 *
 * A prime number is a natural number greater than 1 that has no positive divisors other than 1 and itself.
 * This implementation uses an optimized trial division method. It first handles the base cases for numbers
 * less than or equal to 3. Then, it checks for divisibility by 2 and 3. Finally, it iterates through
 * numbers of the form 6k ± 1 up to the square root of the number.
 *
 * @return `true` if this integer is a prime number, `false` otherwise.
 */
val Int.isPrime: Boolean
    get() {
        if (this <= 1) return false
        if (this <= 3) return true
        if (this % 2 == 0 || this % 3 == 0) return false

        var i = 5
        while (i * i <= this) {
            if (this % i == 0 || this % (i + 2) == 0) return false
            i += 6
        }

        return true
    }