package org.firstinspires.ftc.teamcode.mechanisms
import android.util.Size
import dev.nextftc.hardware.actuators.NextMotor
import dev.nextftc.robot.Mechanism
import dev.nextftc.robot.Telemetry
import dev.nextftc.robot.coroutine.command
import dev.nextftc.units.RotationsPerMinute
import dev.nextftc.units.measuretypes.AngularVelocity
import dev.nextftc.units.volts
import com.aaravdhawan25.pidautotuner.PIDFController;
import com.acmerobotics.dashboard.FtcDashboard
import com.acmerobotics.dashboard.config.Config
import com.acmerobotics.dashboard.telemetry.TelemetryPacket
import com.pedropathing.math.Pose
import dev.nextftc.control.feedback.PIDController
import dev.nextftc.control.filters.EMAFilter
import dev.nextftc.units.Rotations
import dev.nextftc.units.measuretypes.Distance
import dev.nextftc.units.rotationsPerMinute
import kotlin.math.abs

enum class HivePositiones(
    var pos: Pose
) {
    RED_BOTTOM(Pose(58.0, 58.0)),
    RED_TOP(Pose(58.0, 83.0)),
    BLUE_BOTTOM(Pose(83.0, 58.0)),
    BLUE_TOP(Pose(83.0, 83.0)),
}

@Config
object ShooterPIDConfig {
    @JvmField var kP = 0.00025
    @JvmField var kI = 0.0
    @JvmField var kD = 0.0
    @JvmField var kF = 0.000491
}

class Shooter : Mechanism {
    val shooterMotor = NextMotor("ShooterMotor", Rotations.of(1/28.0))

    val shooterController = PIDFController(ShooterPIDConfig.kP, ShooterPIDConfig.kI,
        ShooterPIDConfig.kD, ShooterPIDConfig.kF)
    var rpm = 3500;

    @Volatile var pidEnabled = false
    val getRPM = { rpm }

    constructor() {
        shooterMotor.direction = NextMotor.Direction.FORWARD

        shooterController.setOutputBounds(0.0, 1.0)
    }

    companion object {
        var nectarShootRPM = 12.0
        var pollenShootRPM = 12.0
    }

    override fun periodic() {
        val packet = TelemetryPacket()
        packet.put("RPM", rpm)
        packet.put("ShooterRPM", shooterMotor.encoderVelocity.into(RotationsPerMinute))
        packet.put("ShooterThrottle", shooterMotor.throttle)

        FtcDashboard.getInstance().sendTelemetryPacket(packet)
    }

    fun pidShoot() = infinite {
        val velocity = abs(shooterMotor.encoderVelocity.into(RotationsPerMinute))
        shooterController.setPID(ShooterPIDConfig.kP, ShooterPIDConfig.kI, ShooterPIDConfig.kP)
        val power = shooterController.calculate(velocity, getRPM().toDouble())
        shooterMotor.throttle = power
    }.setEnd { shooterMotor.throttle = 0.0 }

    fun setVoltage(voltage: Double) {
        shooterMotor.voltage = voltage.volts
    }

    fun setThrottle(throttle: Double) =
        infinite {
            shooterMotor.throttle = throttle
        }

    fun increaseRPM() = instant{
        rpm += 25
    }

    fun decreaseRPM() = instant{
        rpm -= 25
    }
}