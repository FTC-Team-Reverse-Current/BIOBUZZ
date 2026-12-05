package org.firstinspires.ftc.teamcode.mechanisms

import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.robot.Mechanism


const val POLLEN_SERVO_POS = 0.0
const val NECTAR_SERVO_POS = 0.667
enum class SizeState(
    var rpm: Double,
    var position: Double,
) {
    POLLEN(Shooter.pollenShootRPM, POLLEN_SERVO_POS),
    NECTAR(Shooter.nectarShootRPM, NECTAR_SERVO_POS),
}

class Sizer : Mechanism {
    val sizeServo = NextServo("BackServo")

    var sizeState: SizeState = SizeState.POLLEN

    fun setSizeState(state: SizeState) =
        instant {
            sizeState = state
            sizeServo.position = state.position
        }
}