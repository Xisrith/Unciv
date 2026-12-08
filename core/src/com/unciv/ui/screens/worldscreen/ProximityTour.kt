package com.unciv.ui.screens.worldscreen

/**
 * Orders items into a closed loop where neighbours in the loop are close to each other on the map,
 * so stepping through it visits a cluster completely before jumping to the next one.
 *
 * Builds a nearest-neighbour tour and then shortens it with 2-opt, which removes the crossings and
 * long back-and-forth jumps a plain nearest-neighbour tour leaves behind.
 * The result only depends on the items and [distance] - not on their input order (ties are broken by
 * [tieBreak]) - so repeated calls give the same loop and stepping forward then back returns to the start.
 */
object ProximityTour {
    /** 2-opt is O(n²) per pass, this bounds the work for huge empires (it almost always converges well before) */
    private const val MAX_PASSES = 30

    fun <T> order(items: List<T>, tieBreak: Comparator<in T>, distance: (T, T) -> Int): List<T> {
        val sorted = items.sortedWith(tieBreak)
        val n = sorted.size
        if (n <= 3) return sorted // every loop of 3 or fewer is the same loop

        val dist = Array(n) { i -> IntArray(n) { j -> if (i == j) 0 else distance(sorted[i], sorted[j]) } }

        // Nearest neighbour, starting at the first item. Ties go to the lower index = tieBreak order.
        val tour = IntArray(n)
        val visited = BooleanArray(n)
        visited[0] = true
        for (step in 1 until n) {
            val from = tour[step - 1]
            var best = -1
            for (candidate in 0 until n) {
                if (visited[candidate]) continue
                if (best == -1 || dist[from][candidate] < dist[from][best]) best = candidate
            }
            tour[step] = best
            visited[best] = true
        }

        // 2-opt on the closed loop: reverse tour[i..j] whenever that makes the loop shorter
        var improved = true
        var passes = 0
        while (improved && passes < MAX_PASSES) {
            improved = false
            passes++
            for (i in 1 until n - 1) {
                for (j in i + 1 until n) {
                    val a = tour[i - 1]
                    val b = tour[i]
                    val c = tour[j]
                    val d = tour[(j + 1) % n]
                    if (dist[a][c] + dist[b][d] < dist[a][b] + dist[c][d]) {
                        tour.reverse(i, j + 1)
                        improved = true
                    }
                }
            }
        }

        return tour.map { sorted[it] }
    }
}
