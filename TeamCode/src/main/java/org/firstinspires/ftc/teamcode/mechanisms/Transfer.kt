package org.firstinspires.ftc.teamcode.mechanisms

import com.acmerobotics.dashboard.FtcDashboard
import com.acmerobotics.dashboard.config.Config
import com.acmerobotics.dashboard.telemetry.TelemetryPacket
import com.pedropathing.ivy.Command
import com.qualcomm.robotcore.hardware.DigitalChannel
import com.qualcomm.robotcore.util.ElapsedTime
import dev.nextftc.hardware.RobotController.hardwareMap
import dev.nextftc.hardware.actuators.NextMotor
import dev.nextftc.hardware.sensors.NextColorDistanceSensor
import dev.nextftc.hardware.sensors.NextDigitalSensor
import dev.nextftc.hardware.sensors.colors.ColorProfile
import dev.nextftc.hardware.sensors.colors.ColorSpace
import dev.nextftc.hardware.sensors.colors.NextColor
import dev.nextftc.robot.Mechanism
import dev.nextftc.robot.Telemetry
import dev.nextftc.robot.triggers.Trigger
import dev.nextftc.units.Degrees
import dev.nextftc.units.Rotations
import dev.nextftc.units.radians
import dev.nextftc.units.volts
import org.firstinspires.ftc.teamcode.helpers.PIDFController
import kotlin.math.abs
import kotlin.math.absoluteValue
import kotlin.math.floor

val yellow = ColorProfile(
    space = ColorSpace.HSV,
    color = NextColor.hsv(90f, 1.0f, 0.008f),
    tolerance = NextColor.hsv(2f, 0.1f, 0.2f),
)

val red = ColorProfile(
    space = ColorSpace.HSV,
    color = NextColor.hsv(30f, 0.8f, 0.01f),
    tolerance = NextColor.hsv(10f, 0.91f, 0.91f),
)

val blue = ColorProfile(
    space = ColorSpace.HSV,
    color = NextColor.hsv(230f, 0.885f, 0.908f),
    tolerance = NextColor.hsv(5f, 0.91f, 0.91f),
)

enum class BallState(val color: ColorProfile) {
    RED(red),
    YELLOW(yellow)
}

@Config
object TransferPIDConfig {
    @JvmField var kP = 0.04
    @JvmField var kI = 0.000
    @JvmField var kD = 0.0015
    @JvmField var kS = 1.0
    @JvmField var kV = 0.0
    @JvmField var kA = 0.0
}

class Transfer : Mechanism {

    val transferMotor = NextMotor("TransferMotor", Rotations.of(1/530.0), cacheTolerance = 0.01);
    val transferSwitch = NextDigitalSensor(
        initializer = { hardwareMap.get(DigitalChannel::class.java, "TransferSwitch") },
        inverted = true // Default is true (returns true when pressed)
    )

    val sensor = NextColorDistanceSensor("ColorSensor")
    val transferController = PIDFController(TransferPIDConfig.kP, TransferPIDConfig.kI,
        TransferPIDConfig.kD, TransferPIDConfig.kS, TransferPIDConfig.kV, TransferPIDConfig.kA)

    val transferTimer = ElapsedTime()
    var desiredPosition = 0.0
    var turning: Boolean = false
    var detecting = true

    @Volatile
    var shooting = false
        set(value) {
            field = value
            if (value) {
                transferController.setBounds(-12.0, 12.0)
                transferController
            } else {
                transferController.setBounds(-7.0, 7.0)
            }
        }

    // 0 -> Pollen, 1 -> Nectar
    val indexer = mutableListOf<Int>()

    constructor() {
        transferMotor.direction = NextMotor.Direction.REVERSE
        transferMotor.zeroPowerBehavior = NextMotor.ZeroPowerBehavior.BRAKE
    }

    override fun periodic() {
        val packet = TelemetryPacket()
        packet.put("Turning", turning)
        packet.put("Shooting Mode", shooting)
        packet.put("Desired Ticks", desiredPosition)
        packet.put("Current Position", transferMotor.encoderPosition.into(Rotations) * 530.0)
        FtcDashboard.getInstance().sendTelemetryPacket(packet)
        super.periodic()
    }

    fun disableShooter() = instant {
        shooting = false
    }

    fun isAtTarget(toleranceTicks: Double = 6.0): Boolean {
        val currentTicks = transferMotor.encoderPosition.into(Rotations) * 530.0
        return abs(currentTicks - desiredPosition) <= toleranceTicks
    }

    override val defaultCommand: Command = infinite {
        val packet = TelemetryPacket()
        sensor.update()
        packet.put("Sensor Hue", sensor.hue)
        packet.put("Sensor Saturation", sensor.saturation)
        packet.put("Sensor Value", sensor.value)
        packet.put("Color Detected", sensor.color)

        if (!shooting && detecting && (sensor.isColor(yellow) || sensor.isColor(red) || sensor.isColor(blue)) && indexer.size < 4) {
            detecting = false
            packet.put("Is Turning?", "Yup!")
            if (sensor.isColor(yellow)) indexer.add(0) else indexer.add(1)
            turnTransfer().schedule()
        } else {
            packet.put("Is Turning?", "Nope!")
        }

        val currentTicks = transferMotor.encoderPosition.into(Rotations) * 530.0
        val error = desiredPosition - currentTicks

        if (abs(error) >= 2.0) {
            val output = transferController.update(currentTicks, desiredPosition, transferTimer.seconds())
            transferMotor.voltage = output.volts
            turning = true
        } else {
            transferMotor.voltage = 0.0.volts
            transferController.reset()
            turning = false
            if (!shooting) {
                detecting = true
            }
        }

        packet.put("TransferPositionTick", currentTicks)
        packet.put("TransferDesiredTick", desiredPosition)
        packet.put("TransferThrottle", transferMotor.throttle)
        FtcDashboard.getInstance().sendTelemetryPacket(packet)
    }

    fun turnTransfer() = instant {
        desiredPosition += (530.0 / 4.0)
    }

    fun dumpSingle() = coroutine {
        desiredPosition -= (530/2)
    }

    fun setVoltage(voltage: Double) = instant {
        transferMotor.voltage = voltage.volts
    }

    fun magneticTurnTransfer() = coroutine {
        var desiredFinalState = 0.0
        val initialPosition = transferMotor.encoderPosition.into(Rotations) * 530
        transferMotor.throttle = 0.5
        while (desiredFinalState == 0.0) {
            if (transferSwitch.isTriggered and (abs(transferMotor.encoderPosition.into(Rotations) * 530) - initialPosition >= 50)) {
                desiredFinalState = transferMotor.encoderPosition.into(Rotations) * 530
            }
        }

        while (abs((transferMotor.encoderPosition.magnitude * 530) - desiredFinalState) >= 2) {
            val output = transferController.update(transferMotor.encoderPosition.into(Rotations) * 530, desiredPosition, transferTimer.seconds())
            transferMotor.voltage = output.volts
        }
    }
}