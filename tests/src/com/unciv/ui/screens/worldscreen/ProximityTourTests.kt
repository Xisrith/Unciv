package com.unciv.ui.screens.worldscreen

import com.unciv.testing.BaseTestRunner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.abs
import kotlin.math.max

@RunWith(BaseTestRunner::class)
class ProximityTourTests {
    private data class P(val name: String, val x: Int, val y: Int)

    private val order = compareBy<P>({ it.x }, { it.y })
    private fun dist(a: P, b: P) = max(abs(a.x - b.x), abs(a.y - b.y))
    private fun tour(points: List<P>) = ProximityTour.order(points, order, ::dist)

    /** Every point of [cluster] forms one unbroken run in the closed loop [loop] */
    private fun isContiguous(loop: List<P>, cluster: Set<P>): Boolean {
        val inCluster = loop.map { it in cluster }
        // Count the cluster's entries into the loop - exactly one if the cluster is one run
        return loop.indices.count { inCluster[it] && !inCluster[(it - 1 + loop.size) % loop.size] } == 1
    }

    @Test
    fun clustersAreVisitedTogether() {
        // Three clusters, interleaved in input order and in x order
        val a = listOf(P("a1", 0, 0), P("a2", 1, 0), P("a3", 0, 1), P("a4", 30, 31))
        val b = listOf(P("b1", 30, 30), P("b2", 31, 30), P("b3", 31, 31))
        val c = listOf(P("c1", 2, 40), P("c2", 1, 41), P("c3", 0, 40))
        val all = listOf(a[0], b[0], c[0], a[1], b[1], c[1], a[2], b[2], c[2], a[3])
        val loop = tour(all)
        assertEquals(all.toSet(), loop.toSet())
        assertTrue(isContiguous(loop, (b + a[3]).toSet()))
        assertTrue(isContiguous(loop, a.take(3).toSet()))
        assertTrue(isContiguous(loop, c.toSet()))
    }

    @Test
    fun resultDoesNotDependOnInputOrder() {
        val points = (0 until 25).map { P("p$it", (it * 7) % 13, (it * 11) % 17) }
        val expected = tour(points)
        assertEquals(expected, tour(points.reversed()))
        assertEquals(expected, tour(points.shuffled(kotlin.random.Random(42))))
    }

    @Test
    fun smallInputs() {
        assertEquals(emptyList<P>(), tour(emptyList()))
        val one = P("x", 3, 3)
        assertEquals(listOf(one), tour(listOf(one)))
    }
}
