package org.firstinspires.ftc.teamcode.mechanisms

import com.aaravdhawan25.pidautotuner.PIDFController
import com.acmerobotics.dashboard.FtcDashboard
import com.acmerobotics.dashboard.telemetry.TelemetryPacket
import com.pedropathing.ivy.Command
import com.qualcomm.robotcore.hardware.DigitalChannel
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

class Transfer : Mechanism {

    val transferMotor = NextMotor("TransferMotor", Rotations.of(1/530.0), cacheTolerance = 0.01);
    val transferSwitch = NextDigitalSensor(
        initializer = { hardwareMap.get(DigitalChannel::class.java, "TransferSwitch") },
        inverted = true // Default is true (returns true when pressed)
    )

    val sensor = NextColorDistanceSensor("ColorSensor")
    val positionController = PIDFController(0.01641, 0.0, 0.00058, 0.0)
    var desiredPosition = 0.0
    var turning: Boolean = false
    var detecting = true

    @Volatile
    var shooting = false
        set(value) {
            field = value
            if (value) {
                positionController.setOutputBounds(-1.0, 1.0)
            } else {
                positionController.setOutputBounds(-0.6, 0.6)
            }
        }

    // 0 -> Pollen, 1 -> Nectar
    val indexer = mutableListOf<Int>()

    constructor() {
        transferMotor.direction = NextMotor.Direction.REVERSE
        transferMotor.zeroPowerBehavior = NextMotor.ZeroPowerBehavior.BRAKE
        positionController.setOutputBounds(-0.4, 0.4)
    }

    override fun periodic() {
        val packet = TelemetryPacket()
        packet.put("Turning", turning)
        packet.put("Shooting Mode", shooting)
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

        if (!shooting && detecting && (sensor.isColor(yellow) || sensor.isColor(red) || sensor.isColor(blue))) {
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
            val output: Double = positionController.calculate(
                desiredPosition, currentTicks
            )
            transferMotor.throttle = -output
            turning = true
        } else {
            transferMotor.throttle = 0.0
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
            val output: Double = positionController.calculate(
                desiredPosition, transferMotor.encoderPosition.into(Rotations) * 530
            )

            transferMotor.throttle = -output
        }
    }
}