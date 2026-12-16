package org.firstinspires.ftc.teamcode.helpers

// YOU MUST MUST MUST FORMAT IT AS DISTANCE, RPM!!!!
class SegmentedRegression {
    var points: Array<Pair<Double, Double>>
    var lines: MutableList<Pair<Pair<Double, Double>, (Double) -> Double>> = mutableListOf<Pair<Pair<Double, Double>, (Double) -> Double>>()
    var distanceArray: Array<Double> = arrayOf<Double>()

    constructor(points: Array<Pair<Double, Double>>) {
        this.points = points

        // Cool method for looping through len - 1
        for (i in 0 until points.size - 1) {
            val coefficient = (points[i + 1].second - points[i].second) / (points[i + 1].first - points[i].first)
            val intercept = points[i].second - (points[i].first * coefficient)
            lines.add(
                Pair(Pair(points[i].first, points[i + 1].first)
                ) { input: Double -> (coefficient * input) + intercept }
            )
        }

        this.distanceArray = points.map{it.first}.toTypedArray()
    }

    fun calculate(distance: Double): Double {
        val properLine = lines.firstOrNull{it.first == findSurroundingNumbers(this.distanceArray, distance)}

        if (properLine == null) return 3500.0
        return properLine.second(distance)
    }
}

fun findSurroundingNumbers(list: Array<Double>, target: Double): Pair<Double, Double>? {
    return list.sorted().zipWithNext().find { (low, high) -> target in low..high }
}