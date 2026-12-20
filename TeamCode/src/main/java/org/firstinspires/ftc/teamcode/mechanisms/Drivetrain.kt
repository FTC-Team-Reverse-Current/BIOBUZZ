package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.follower.Follower
import com.pedropathing.follower.ManualDrive
import com.pedropathing.ivy.Command
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.Gamepad
import com.qualcomm.robotcore.hardware.IMU
import dev.nextftc.hardware.actuators.NextMotor
import dev.nextftc.hardware.sensors.NextIMU
import dev.nextftc.hardware.sensors.NextPinpoint
import dev.nextftc.robot.Mechanism
import dev.nextftc.robot.coroutine.command
import dev.nextftc.robot.Telemetry
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit
import org.firstinspires.ftc.teamcode.overrides.MecanumKinematics
import org.firstinspires.ftc.teamcode.overrides.mecanumDrive
import org.firstinspires.ftc.teamcode.overrides.mecanumDriveFieldCentric

const val STRAFE_COMPENSATION = 1.2

class Drivetrain(
    private val follower: Follower,
    var left_stick_y: () -> Float,
    var left_stick_x: () -> Float,
    var right_stick_x: () -> Float,
    val heading: () -> Double
) : Mechanism {

    val c = command {

    }


    override val defaultCommand: Command
        get() = infinite {
            val powers = ManualDrive.fieldCentric(
                -left_stick_y().toDouble(),
                -left_stick_x().toDouble(),
                -right_stick_x().toDouble(),
                heading()
            )

            ManualDrive.driveOrHold(follower, powers);
        }


}
