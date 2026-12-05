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
import kotlin.math.pow

@Config
object ShooterPIDConfig {
    @JvmField var kP = 0.015
    @JvmField var kI = 0.0
    @JvmField var kD = 0.0
    @JvmField var kF = 0.0
}

class Shooter : Mechanism {
    val shooterMotor = NextMotor("ShooterMotor", Rotations.of(1/28.0))
    val filter = EMAFilter(0.2)

    val shooterController = PIDFController(ShooterPIDConfig.kP, ShooterPIDConfig.kI,
        ShooterPIDConfig.kD, ShooterPIDConfig.kF)
    var rpm = 3500;
    var regressionRPM = 3500.0;

    @Volatile var pidEnabled = false
    val getRPM = { rpm }
    val getRegressionRPM = { regressionRPM }

    var poseFunction: () -> Pose

    constructor(poseFunction: () -> Pose) {
        shooterMotor.direction = NextMotor.Direction.FORWARD
        this.poseFunction = poseFunction
        shooterController.setOutputBounds(0.0, 1.0)
        shooterMotor.zeroPowerBehavior = NextMotor.ZeroPowerBehavior.BRAKE
    }

    companion object {
        var nectarShootRPM = 12.0
        var pollenShootRPM = 12.0
    }

    override fun periodic() {
        val packet = TelemetryPacket()
        packet.put("RPM", rpm)
        packet.put("Regression RPM", regressionRPM)
        shooterController.setPID(ShooterPIDConfig.kP, ShooterPIDConfig.kI, ShooterPIDConfig.kD)
        packet.put("ShooterRPM", shooterMotor.encoderVelocity.into(RotationsPerMinute))
        packet.put("ShooterThrottle", shooterMotor.throttle)

        FtcDashboard.getInstance().sendTelemetryPacket(packet)
    }

    fun pidShoot() = infinite {
        val velocity = filter.calculate(abs(shooterMotor.encoderVelocity.into(RotationsPerMinute)))
        val power = shooterController.calculate(velocity, getRPM().toDouble())
        shooterMotor.throttle = power
    }.setEnd { shooterMotor.throttle = 0.0 }

    fun pidRegressionShoot() = infinite {
        val packet = TelemetryPacket()
        val pose = poseFunction()
        val closest = HivePositions.entries.minByOrNull { pose.distance(it.pos) }

        if (closest == null) return@infinite

        val distance = pose.distance(closest.pos)

        // y=0.233333x^{3}-26.92857x^{2}+990.95238x-8219.28571
        val desiredRPM = 0.233333 * distance.pow(3) - 26.92857 * distance.pow(2) + 990.95238 * distance - 8219.28571
        val velocity = filter.calculate(abs(shooterMotor.encoderVelocity.into(RotationsPerMinute)))
        val power = shooterController.calculate(velocity, desiredRPM.coerceIn(2000.0, 4000.0))
        packet.put("TargetRPM", desiredRPM)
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