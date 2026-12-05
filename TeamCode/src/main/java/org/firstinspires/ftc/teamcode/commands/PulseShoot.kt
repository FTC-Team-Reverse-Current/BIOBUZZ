package org.firstinspires.ftc.teamcode.commands

import dev.nextftc.robot.coroutine.command
import dev.nextftc.units.RotationsPerMinute
import org.firstinspires.ftc.teamcode.mechanisms.Shooter
import org.firstinspires.ftc.teamcode.mechanisms.SizeState
import org.firstinspires.ftc.teamcode.mechanisms.Sizer
import org.firstinspires.ftc.teamcode.mechanisms.Transfer
import kotlin.math.abs

fun pulseShoot(transfer: Transfer, shooter: Shooter, sizer: Sizer) = command {
    fork(shooter.pidRegressionShoot())
    transfer.shooting = true

    try {
        while (true) {
            while (abs(shooter.shooterMotor.encoderVelocity.into(RotationsPerMinute) - shooter.getRegressionRPM()) >= 150) {
                yield()
            }
            if (transfer.indexer.isNotEmpty()) {
                val desiredState = if (transfer.indexer.first() == 0) SizeState.POLLEN else SizeState.NECTAR
                await(sizer.setSizeState(desiredState))
                transfer.indexer.removeAt(0)
            }
            await(transfer.turnTransfer())
            while (!transfer.isAtTarget(6.0)) {
                yield()
            }
            yield()
        }
    } finally {
        transfer.shooting = false
    }
}.setPriority(1)