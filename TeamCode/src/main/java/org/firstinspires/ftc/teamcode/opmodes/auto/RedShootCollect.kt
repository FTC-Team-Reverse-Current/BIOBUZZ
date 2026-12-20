package org.firstinspires.ftc.teamcode.opmodes.auto

import com.pedropathing.api.Paths
import com.pedropathing.api.PoseFactory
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

@NextAutonomous(name = "Red Shoot Collect")
class RedShootCollect(private val robot: BiobuzzBot) : NextOpMode(robot) {


    private val poseFactory = PoseFactory.degrees()

    private val start = poseFactory.of(34.531, 8.3549, 90.0)
    private val path1 = poseFactory.of(58.484, 12.5793, 90.0)
    private val point2Start = poseFactory.of(58.484, 12.5793, 90.0)
    private val point2 = poseFactory.of(35.7773, 9.6095, 180.0)
    private val point3Start = poseFactory.of(35.7773, 9.6095, 180.0)
    private val point3 = poseFactory.of(9.0325, 6.0478, 180.0)
    private val point4 = poseFactory.of(27.2255, 6.5875, -178.3008)
    private val point5Start = poseFactory.of(27.2255, 6.5875, 180.0)
    private val point5 = poseFactory.of(11.6526, 100.7154, 90.0)

    fun path1(): Path = Paths.line(start, path1).linear(start, path1)

    fun path2(): Path = Paths.line(point2Start, point2).linear(point2Start, point2)

    fun path3(): Path = Paths.line(point3Start, point3).linear(point3Start, point3)

    fun path4(): Path = Paths.line(point3, point4).reverseTangent()

    fun path5(): Path = Paths.line(point5Start, point5).linear(point5Start, point5)
    init {
        robot.pedro.follower.setPose(start)
    }

    fun routine() = sequential(
        waitMs(5000.0),
        PedroCommands.follow(robot.pedro.follower, path1()).requiring(robot.pedro),
        pulseShoot(robot.transfer, robot.shooter, robot.sizer).raceWith(waitMs(10000.0)),
        PedroCommands.follow(robot.pedro.follower, path2()).requiring(robot.pedro),
        command{awaitAll(robot.intake.setVoltage(INTAKE_VOLTAGE),PedroCommands.follow(robot.pedro.follower, path3()).requiring(robot.pedro).raceWith(waitMs(2000.0)))},
        robot.intake.setVoltage (0.0),
        PedroCommands.follow(robot.pedro.follower, path4()).requiring(robot.pedro),
        PedroCommands.follow(robot.pedro.follower, path5()).requiring(robot.pedro),

    )

    override fun start() {
        routine().schedule()
    }

    override fun end() {
        OpModeStorage.autonomousEndPose = robot.pedro.follower.pose()
    }
}

