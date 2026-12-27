package org.firstinspires.ftc.teamcode.commands

import com.acmerobotics.dashboard.FtcDashboard
import com.acmerobotics.dashboard.telemetry.TelemetryPacket
import com.pedropathing.ivy.commands.Commands.waitMs
import dev.nextftc.robot.coroutine.command
import dev.nextftc.units.RotationsPerMinute
import org.firstinspires.ftc.teamcode.mechanisms.Shooter
import org.firstinspires.ftc.teamcode.mechanisms.SizeState
import org.firstinspires.ftc.teamcode.mechanisms.Sizer
import org.firstinspires.ftc.teamcode.mechanisms.Transfer
import kotlin.math.abs

fun pulseShoot(transfer: Transfer, shooter: Shooter, sizer: Sizer) = command {
    fork(shooter.pidShoot())
    transfer.shooting = true

    try {
        while (true) {
            if (transfer.indexer.isNotEmpty()) {
                val desiredState = if (transfer.indexer.first() == 0) SizeState.POLLEN else SizeState.NECTAR
                await(sizer.setSizeState(desiredState))
                transfer.indexer.removeAt(0)
            }
            while (!shooter.isAtTarget(thresholdRPM = 50.0, requiredDurationSeconds = 0.2)) {
                val error = abs(shooter.shooterMotor.encoderVelocity.into(RotationsPerMinute) - shooter.getRPM().toDouble())
                val packet = TelemetryPacket()
                packet.put("Error", error)
                FtcDashboard.getInstance().sendTelemetryPacket(packet)
                yield()
            }
            await(transfer.turnTransfer())
            while (!transfer.isAtTarget(6.0)) {
                yield()
            }
            await(waitMs(300.0))
            yield()
        }
    } finally {
        transfer.shooting = false
    }
}.setPriority(1).requiring(transfer, shooter, sizer)