(ns aoc.day03
  (:require [aoc.util :as util])
  (:require [clojure.string :as str])
  (:require [clojure.set :as sets]))

(defn tile? [tiles point] (contains? tiles point))

(defn square-at? [tiles point size]
  (let [[y, x] point
        corners [[y x]
                 [(+ y size) x]
                 [y (+ x size)]
                 [(+ y size) (+ x size)]]]

    (every? (fn [corner] (tile? tiles corner)) corners)))

(defn count-squares-at [tiles max point]
  (count (filter (fn [size] (square-at? tiles point size)) (range 1 max))))

(defn parse-grid [input]
  (let [lines (util/lines input)
        height (count lines)
        width (count (first lines))
        coords (util/grid-points height width)
        grid (set (filter (fn [coord] (= \# (nth (nth lines (first coord)) (last coord)))) coords))]
    [height width grid]))

(defn part1 [input]
  (let [[height width tiles] (parse-grid input)]
    (reduce
     +
     (map
      (fn [tile] (count-squares-at tiles (max width height) tile))
      (filter (fn [tile] (tile? tiles tile)) tiles)))))

(defn part2 [input] nil)