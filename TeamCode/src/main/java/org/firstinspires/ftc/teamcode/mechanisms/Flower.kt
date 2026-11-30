package org.firstinspires.ftc.teamcode.mechanisms

import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.robot.Mechanism

val LEFT_POS = doubleArrayOf(0.222222, 0.555556)
val RIGHT_POS = doubleArrayOf(0.444444, 0.0116667)

class Arm : Mechanism {

    val leftServo = NextServo("armLeft")
    val rightServo = NextServo("armRight")

    var down : Boolean = false

    fun flip() = instant {
        val set = if (down) 1 else 0
        leftServo.position = LEFT_POS[set]
        rightServo.position = RIGHT_POS[set]
    }

    fun turnArm(position: Double) =
        instant {
            leftServo.position = position
            rightServo.position = position
        }
}