package org.firstinspires.ftc.teamcode.mechanisms

import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.robot.Mechanism

val LEFT_POS = doubleArrayOf(0.0, 1.0)
val RIGHT_POS = doubleArrayOf(1.0, 0.0)

class Arm : Mechanism {

    val leftServo = NextServo("flowerLeft")
    val rightServo = NextServo("flowerRight")

    var down : Boolean = true

    fun flip() = instant {
        val set = if (down) 1 else 0
        leftServo.position = LEFT_POS[set]
        rightServo.position = RIGHT_POS[set]
        down = !down
    }

    fun turnArm(position: Double) =
        instant {
            leftServo.position = position
            rightServo.position = position
        }
}