package org.firstinspires.ftc.teamcode.opmodes.auto

import com.pedropathing.api.Paths
import com.pedropathing.api.PoseFactory
import com.pedropathing.ivy.Command
import com.pedropathing.ivy.commands.Commands.waitMs
import com.pedropathing.ivy.groups.Groups.sequential
import com.pedropathing.ivy.pedro.PedroCommands
import com.pedropathing.paths.Path
import dev.nextftc.robot.coroutine.command
import dev.nextftc.robot.opmode.NextAutonomous
import dev.nextftc.robot.opmode.NextOpMode
import org.firstinspires.ftc.teamcode.BiobuzzBot
import org.firstinspires.ftc.teamcode.INTAKE_VOLTAGE
import org.firstinspires.ftc.teamcode.OpModeStorage
import org.firstinspires.ftc.teamcode.commands.pulseShoot

@NextAutonomous(name="Shoot Collect Shoot")
class CloseAuto6(private val robot: BiobuzzBot) : NextOpMode(robot) {




    private val poseFactory = PoseFactory.degrees()

    private val start = poseFactory.of(34.4313, 10.8442, 90.0)
    private val path1 = poseFactory.of(58.1332, 11.1398, 90.0)
    private val point2Start = poseFactory.of(58.1332, 11.1398, 90.0)
    private val point2 = poseFactory.of(35.5911, 11.0618, 180.0)
    private val point3Start = poseFactory.of(35.5911, 11.0618, 180.0)
    private val point3 = poseFactory.of(8.2582, 8.5791, 180.0)
    private val point4Start = poseFactory.of(8.2582, 8.5791, 180.0)
    private val point4 = poseFactory.of(57.9159, 11.1777, 90.0)
    private val point5Start = poseFactory.of(57.9159, 11.1777, 90.0)
    private val point5 = poseFactory.of(12.5623, 96.6579, 0.0)
    private val point5Control1 = poseFactory.of(4.8589, 44.3224, 0.0)
    private val point5Control2 = poseFactory.of(18.0134, 92.0817, 0.0)

    fun path1(): Path = Paths.line(start, path1).linear(start, path1)

    fun path2(): Path = Paths.line(point2Start, point2).linear(point2Start, point2)

    fun path3(): Path = Paths.line(point3Start, point3).linear(point3Start, point3)

    fun path4(): Path = Paths.line(point4Start, point4).linear(point4Start, point4)

    fun path5(): Path = Paths.curve(point5Start, point5Control1, point5Control2, point5).linear(point5Start, point5)
    init {
        robot.pedro.follower.setPose(start)
    }

    fun routine(): Command = sequential(
        waitMs(5000.0),
        PedroCommands.follow(robot.pedro.follower, path1()).requiring(robot.pedro),
        pulseShoot(robot.transfer, robot.shooter, robot.sizer).raceWith(waitMs(3000.0)),
        PedroCommands.follow(robot.pedro.follower, path2()).requiring(robot.pedro),
        command{awaitAll(robot.intake.setVoltage(INTAKE_VOLTAGE).raceWith(waitMs(3000.0)),PedroCommands.follow(robot.pedro.follower, path3()).requiring(robot.pedro).raceWith(waitMs(3000.0)))},
        robot.intake.setVoltage (0.0),
        PedroCommands.follow(robot.pedro.follower, path4()).requiring(robot.pedro),
        pulseShoot(robot.transfer, robot.shooter, robot.sizer).raceWith(waitMs(3000.0)),
        PedroCommands.follow(robot.pedro.follower, path5()).requiring(robot.pedro),

        )

    override fun start() {
        routine().schedule()
    }

    override fun end() {
        OpModeStorage.autonomousEndPose = robot.pedro.follower.pose()
    }
}
