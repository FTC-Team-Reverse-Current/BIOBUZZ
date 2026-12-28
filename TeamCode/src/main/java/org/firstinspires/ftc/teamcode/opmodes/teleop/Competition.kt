package org.firstinspires.ftc.teamcode.opmodes.teleop

import com.acmerobotics.dashboard.FtcDashboard
import com.acmerobotics.dashboard.canvas.Canvas
import com.acmerobotics.dashboard.telemetry.TelemetryPacket
import com.pedropathing.follower.ManualDrive
import com.pedropathing.ivy.commands.Commands.waitMs
import com.qualcomm.robotcore.util.ElapsedTime
import dev.nextftc.robot.Telemetry
import dev.nextftc.robot.opmode.NextOpMode
import dev.nextftc.robot.opmode.NextTeleop
import dev.nextftc.robot.triggers.CommandGamepad
import dev.nextftc.robot.triggers.Trigger
import dev.nextftc.units.Rotations
import dev.nextftc.units.RotationsPerMinute
import org.firstinspires.ftc.teamcode.BiobuzzBot
import org.firstinspires.ftc.teamcode.OpModeStorage
import org.firstinspires.ftc.teamcode.commands.TagAutoAim
import org.firstinspires.ftc.teamcode.commands.pulseShoot
import org.firstinspires.ftc.teamcode.commands.safeIntake
import org.firstinspires.ftc.teamcode.mechanisms.SizeState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

const val MIN_TRIGGER = 0.1
const val INTAKE_VOLTAGE = 6.0

val ANALOG_POS_RANGE = 0.1..1.0
val ANALOG_NEG_RANGE = -1.0..-0.1

const val DEFAULT_TURRET_POS = 0.5

const val SHOOTER_RPM_INCREMENT = 0.2

@NextTeleop(name = "Competition TeleOp")
class NewTele(
    val robot: BiobuzzBot,
) : NextOpMode(robot) {

    val robotTimer = ElapsedTime()

    override fun periodic() {
        Telemetry.log(
            "Current RPM: ",
            robot.shooter.shooterMotor.encoderVelocity
                .into(RotationsPerMinute)
                .toString(),
        )

        Telemetry.log(
            "Manual RPM",
            robot.shooter.getRPM()
        )

        val x: Double = robot.pedro.follower.pose().x() - 72.0
        val y: Double = 72 - robot.pedro.follower.pose().y()
        val heading: Double = robot.pedro.follower.pose().heading() - PI / 2


        val packet = TelemetryPacket()
        val fieldOverlay: Canvas = packet.fieldOverlay()

        fieldOverlay.setStroke("#3F51B5")
        fieldOverlay.setStrokeWidth(1)
        fieldOverlay.strokeCircle(x, y, 9.0)

        val arrowX: Double = x + 9.0 * cos(heading)
        val arrowY: Double = y + 9.0 * sin(heading)
        fieldOverlay.strokeLine(x, y, arrowX, arrowY)

        val currentPose = robot.pedro.follower.pose()
        packet.put("Pose x", (currentPose.x() - 72))
        packet.put("Pose y", (72 - currentPose.y()))
        packet.put("Left Servo Pose", robot.flower.leftServo.position)
        packet.put("Right Servo Pose", robot.flower.rightServo.position)

        packet.put("Pose heading", (currentPose.heading() + ((Math.PI) / 2)))
        packet.fieldOverlay().setFill("blue").fillRect(-20.0, -20.0, 40.0, 40.0);

        FtcDashboard.getInstance().sendTelemetryPacket(packet)

//        val powers = ManualDrive.fieldCentric(
//            -gamepad1.left_stick_y.toDouble(),
//            -gamepad1.left_stick_x.toDouble(),
//            -gamepad1.right_stick_x.toDouble(),
//            robot.pedro.follower.pose().heading()
//        )

//        ManualDrive.driveOrHold(robot.pedro.follower, powers);

        val forward = -gamepad1.left_stick_y.toDouble()
        val lateral = -gamepad1.left_stick_x.toDouble()
        val turn = gamepad1.right_stick_x.toDouble()

        robot.pedro.follower.manual(forward, lateral, turn)
        robot.pedro.follower.update()
    }

    override fun start() {
        robot.pedro.follower.setPose(OpModeStorage.autonomousEndPose)
        robot.pedro.follower.update()

        val driver = CommandGamepad(gamepad1)
        val aux = CommandGamepad(gamepad2)

        robot.sizer.setSizeState(SizeState.POLLEN)

        robot.transfer.desiredPosition = robot.transfer.transferMotor.encoderPosition.into(Rotations) * 530

        driver.rightTrigger.isOver(MIN_TRIGGER).whileTrue(robot.intake.setVoltage(9.0))
        driver.a.onTrue(robot.flower.flip())
        driver.y.onTrue(robot.resetPos())
        driver.b.onTrue(robot.transfer.turnTransfer())

        aux.rightTrigger.isOver(MIN_TRIGGER).whileTrue(pulseShoot(robot.transfer, robot.shooter, robot.sizer)).onFalse(robot.transfer.disableShooter())
        aux.leftTrigger.isOver(MIN_TRIGGER).whileTrue(robot.shooter.pidShoot())
        aux.b.onTrue(robot.transfer.turnTransfer())
        aux.y.onTrue(robot.transfer.dumpSingle())
        aux.a.whileTrue(TagAutoAim(robot.limelight, robot.turret)).whileFalse(robot.turret.setVoltage(0.0))
        aux.x.whileTrue(robot.shooter.setVoltage(8.5))


        aux.dpadLeft.onTrue(robot.sizer.setSizeState(SizeState.NECTAR))
        aux.dpadRight.onTrue(robot.sizer.setSizeState(SizeState.POLLEN))
        aux.dpadUp.onTrue(robot.shooter.increaseRPM())
        aux.dpadDown.onTrue(robot.shooter.decreaseRPM())

        aux.leftStickX.isBetween(ANALOG_POS_RANGE).whileTrue(
            robot.turret.turnTurret {
                -gamepad2.left_stick_x.toDouble()
            },
        )
        aux.leftStickX.isBetween(ANALOG_NEG_RANGE).whileTrue(
            robot.turret.turnTurret {
                -gamepad2.left_stick_x.toDouble()
            },
        )

        // TODO Auto
    }
}
