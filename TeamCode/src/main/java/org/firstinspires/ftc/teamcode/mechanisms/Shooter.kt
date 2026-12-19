package org.firstinspires.ftc.teamcode.mechanisms
import android.util.Size
import dev.nextftc.hardware.actuators.NextMotor
import dev.nextftc.robot.Mechanism
import dev.nextftc.robot.Telemetry
import dev.nextftc.robot.coroutine.command
import dev.nextftc.units.RotationsPerMinute
import dev.nextftc.units.measuretypes.AngularVelocity
import dev.nextftc.units.volts
import com.acmerobotics.dashboard.FtcDashboard
import com.acmerobotics.dashboard.config.Config
import com.acmerobotics.dashboard.telemetry.TelemetryPacket
import com.pedropathing.math.Pose
import com.qualcomm.robotcore.util.ElapsedTime
import dev.nextftc.control.feedback.PIDController
import dev.nextftc.control.filters.EMAFilter
import dev.nextftc.units.Rotations
import dev.nextftc.units.measuretypes.Distance
import dev.nextftc.units.rotationsPerMinute
import org.firstinspires.ftc.teamcode.helpers.PIDFController
import org.firstinspires.ftc.teamcode.helpers.SegmentedRegression
import kotlin.math.abs
import kotlin.math.pow

@Config
object ShooterPIDConfig {
    @JvmField var kP = 0.0235
    @JvmField var kI = 0.0
    @JvmField var kD = 0.0001
    @JvmField var kS = 0.9
    @JvmField var kV = 0.00243
    @JvmField var kA = 0.001
}

class Shooter : Mechanism {
    val shooterMotor = NextMotor("ShooterMotor", Rotations.of(1/28.0))

    val shooterController = PIDFController(ShooterPIDConfig.kP, ShooterPIDConfig.kI,
        ShooterPIDConfig.kD, ShooterPIDConfig.kS, ShooterPIDConfig.kV, ShooterPIDConfig.kA)
    val shooterRegression = SegmentedRegression(arrayOf(
        30.0 to 3000.0,
        40.0 to 3500.0
    ))
    val shooterFilter = EMAFilter(0.2)

    val shooterTimer = ElapsedTime()
    val targetTimer = ElapsedTime()
    var manualRPM = 3500
    val regressionRPM = 0.0
    val getRPM = { manualRPM }

    var poseFunction: () -> Pose

    constructor(poseFunction: () -> Pose) {
        shooterMotor.direction = NextMotor.Direction.FORWARD
        this.poseFunction = poseFunction
        shooterController.setBounds(0.0, 12.0)
        shooterMotor.zeroPowerBehavior = NextMotor.ZeroPowerBehavior.BRAKE
        shooterTimer.reset()
    }

    fun isAtTarget(
        targetRPM: Double = getRPM().toDouble(),
        thresholdRPM: Double = 20.0,
        requiredDurationSeconds: Double = 0.200
    ): Boolean {
        val currentRPM = abs(shooterMotor.encoderVelocity.into(RotationsPerMinute))
        val error = abs(currentRPM - targetRPM)

        if (error > thresholdRPM) {
            targetTimer.reset()
            return false
        }

        return targetTimer.seconds() >= requiredDurationSeconds
    }

    override fun periodic() {
        val packet = TelemetryPacket()
        shooterController.setValues(ShooterPIDConfig.kP, ShooterPIDConfig.kI, ShooterPIDConfig.kD,
            ShooterPIDConfig.kS, ShooterPIDConfig.kV, ShooterPIDConfig.kA)

        packet.put("Current RPM:", shooterFilter.calculate(shooterMotor.encoderVelocity.into(RotationsPerMinute)))
        packet.put("Manual RPM:", getRPM())
        FtcDashboard.getInstance().sendTelemetryPacket(packet)
    }

    fun pidShoot() = infinite {
        val velocity = abs(shooterMotor.encoderVelocity.into(RotationsPerMinute))

        val power = shooterController.update(velocity, getRPM().toDouble(), shooterTimer.seconds())

        shooterMotor.voltage = power.volts
    }.setEnd { shooterMotor.throttle = 0.0 }

    fun pidRegressionShoot() = infinite {
        val packet = TelemetryPacket()
        val pose = poseFunction()
        val closest = HivePositions.entries.minByOrNull { pose.distance(it.pos) }

        if (closest == null) return@infinite

        val distance = pose.distance(closest.pos)

        val velocity = abs(shooterMotor.encoderVelocity.into(RotationsPerMinute))

        val regressionRPM = shooterRegression.calculate(distance)

        val power = shooterController.update(velocity, regressionRPM, shooterTimer.seconds())
        packet.put("Regression RPM", regressionRPM)

        shooterMotor.voltage = power.volts
    }.setEnd { shooterMotor.throttle = 0.0 }

    fun setVoltage(voltage: Double) = instant {
        shooterMotor.voltage = voltage.volts
    }

    fun setThrottle(throttle: Double) =
        infinite {
            shooterMotor.throttle = throttle
        }

    fun increaseRPM() = instant{
        manualRPM += 25
    }

    fun decreaseRPM() = instant{
        manualRPM -= 25
    }
}