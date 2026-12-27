package org.firstinspires.ftc.teamcode.commands

import com.acmerobotics.dashboard.FtcDashboard
import com.acmerobotics.dashboard.telemetry.TelemetryPacket
import com.qualcomm.robotcore.util.ElapsedTime
import dev.nextftc.robot.coroutine.command
import org.firstinspires.ftc.teamcode.helpers.PIDFController
import org.firstinspires.ftc.teamcode.mechanisms.Limelight
import org.firstinspires.ftc.teamcode.mechanisms.Turret
import kotlin.math.abs

fun TagAutoAim(limelight: Limelight, turret: Turret) = command {
    val turningController = PIDFController(0.3, 0.0, 0.0, 0.0, 0.0, 0.0)
    val timer = ElapsedTime()

    try {
        while (true) {
            val packet = TelemetryPacket()
            val desiredAngle = limelight.getAngle()

            packet.put("Desired Angle", desiredAngle)

            if (abs(desiredAngle) > 1.0) {
                val output = turningController.update(desiredAngle, 0.0, timer.seconds())
                await(turret.setVoltage(output))
            } else {
                turningController.reset()
                await(turret.setVoltage(0.0))
            }

            FtcDashboard.getInstance().sendTelemetryPacket(packet)
            yield()
        }
    } finally {
        turret.setVoltage(0.0)
    }
}.requiring(turret)