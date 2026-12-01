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
    val positionController = PIDFController(0.01641,0.0,0.00058,0.0)
    var desiredPosition = 0.0
    var turning: Boolean = false
    val index = Array(5) { i -> ""}


    constructor() {
        transferMotor.direction = NextMotor.Direction.REVERSE
        transferMotor.zeroPowerBehavior = NextMotor.ZeroPowerBehavior.BRAKE
        positionController.setOutputBounds(-0.3, 0.3);
    }

    override fun periodic() {
        val packet = TelemetryPacket()
        packet.put("Turning", turning)
        FtcDashboard.getInstance().sendTelemetryPacket(packet)
        super.periodic()
    }


    val balls = mutableListOf(BallState.YELLOW, BallState.YELLOW, BallState.YELLOW, BallState.YELLOW)

    fun <T> Array<T>.shiftRight(positions: Int, fillValue: T) {
        if (isEmpty() || positions <= 0) return
        val shift = positions.coerceAtMost(size)

        copyInto(destination = this, destinationOffset = shift, startIndex = 0, endIndex = size - shift)
        fill(fillValue, fromIndex = 0, toIndex = shift)
    }


//    override val defaultCommand: Command = infinite {
//        val packet = TelemetryPacket()
//        sensor.update()
//        packet.put("Sensor Hue", sensor.hue)
//        packet.put("Sensor Saturation", sensor.saturation)
//        packet.put("Sensor Value", sensor.value)
//        packet.put("Color Detected", sensor.color)
//        detectingBalls.onTrue(turnTransfer())
//        if (sensor.isColor(yellow)||sensor.isColor(red)||sensor.isColor(blue)) {
//            packet.put("Is Turning?", "Yup!")
//        } else {
//            packet.put("Is Turning?", "Nope!")
//        }
//        FtcDashboard.getInstance().sendTelemetryPacket(packet)
//    }

    override val defaultCommand: Command = coroutine {
        val packet = TelemetryPacket()
        sensor.update()
        packet.put("Sensor Hue", sensor.hue)
        packet.put("Sensor Saturation", sensor.saturation)
        packet.put("Sensor Value", sensor.value)
        packet.put("Color Detected", sensor.color)
        if (sensor.isColor(yellow) || sensor.isColor(red) || sensor.isColor(blue) && index[4]=="") {
            index.shiftRight(1, "")
            await(turnTransfer())
            index[0] = sensor.color.toString()
        }
    }

    fun turnTransfer() = coroutine {
        desiredPosition += (530/4)


        while (abs((transferMotor.encoderPosition.magnitude * 530) - desiredPosition) >= 2) {
            val packet = TelemetryPacket()
            val output: Double = positionController.calculate(
                desiredPosition, transferMotor.encoderPosition.into(Rotations) * 530
            );

            transferMotor.throttle = -output

            packet.put("TransferPositionTick", transferMotor.encoderPosition.into(Rotations) * 530)
            packet.put("TransferThrottle", transferMotor.throttle)
            packet.put("TransferOutput", output)
            packet.put("TransferDistanceFromDesired", abs(transferMotor.encoderPosition.magnitude * 530) - desiredPosition)
            FtcDashboard.getInstance().sendTelemetryPacket(packet)

            yield()
        }
        transferMotor.throttle = 0.0;
    }

    fun magneticTurnTransfer() = coroutine {
        var desiredFinalState = 0.0
        transferMotor.throttle = 0.5
        while (desiredFinalState == 0.0) {
            if (transferSwitch.isTriggered) {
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

    fun transferShoot() = infinite {
        transferMotor.voltage = 11.0.volts;
    }.setEnd {
        transferMotor.throttle = 0.0;
    }

    fun dumpSingle() = coroutine {
        desiredPosition -= (530/2)
        await(turnTransfer())
    }

    fun next90increment() = coroutine {
        desiredPosition = floor(((transferMotor.encoderPosition.into(Rotations) * 530) / (530/4)) )* (530/4)
        await(turnTransfer())
    }
}