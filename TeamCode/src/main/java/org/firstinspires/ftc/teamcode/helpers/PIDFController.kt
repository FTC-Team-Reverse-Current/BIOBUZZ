package org.firstinspires.ftc.teamcode.helpers

import kotlin.math.withSign

class PIDFController {
    var kP: Double
    var kI: Double
    var kD: Double
    var kS: Double
    var kV: Double
    var kA: Double

    private var integral: Double = 0.0
    private var firstTick: Boolean = true
    private var prevTick: Double = 0.0
    private var prevError: Double = 0.0
    private var prevDesired: Double = 0.0

    private var min: Double = -12.0
    private var max: Double = 12.0

    constructor(kP: Double, kI: Double, kD: Double, kS: Double, kV: Double, kA: Double) {
        this.kP = kP
        this.kI = kI
        this.kD = kD
        this.kS = kS
        this.kV = kV
        this.kA = kA
    }

    fun update(measured: Double, desired: Double, tick: Double): Double {
        val err = desired - measured

        val sign = if (err != 0.0) err else desired

        if (firstTick) {
            firstTick = false
            prevTick = tick
            prevError = err
            prevDesired = desired
            val initialFF = (1.0.withSign(sign) * kS) + (desired * kV)
            return (err * kP + initialFF).coerceIn(min, max)
        }

        val dt = tick - prevTick
        if (dt <= 0.0) {
            val fallbackFF = 1.0.withSign(sign) * kS + desired * kV
            return (err * kP + fallbackFF).coerceIn(min, max)
        }

        integral += err * dt

        val derivative = (err - prevError) / dt
        val pidOutput = err * kP + integral * kI + derivative * kD

        val desiredAccel = (desired - prevDesired) / dt
        val ffOutput = 1.0.withSign(sign) * kS + desired * kV + desiredAccel * kA

        val output = pidOutput + ffOutput

        prevTick = tick
        prevError = err
        prevDesired = desired

        return output.coerceIn(min, max)
    }

    fun setValues(kP: Double = this.kP, kI: Double = this.kI, kD: Double = this.kD, kS: Double = this.kS, kV: Double = this.kV, kA: Double = this.kA) {
        this.kP = kP
        this.kI = kI
        this.kD = kD
        this.kS = kS
        this.kV = kV
        this.kA = kA
    }

    fun reset() {
        this.prevError = 0.0
        this.prevDesired = 0.0
        this.integral = 0.0
        this.firstTick = true
    }

    fun setBounds(min: Double, max: Double) {
        this.min = min
        this.max = max
    }
}