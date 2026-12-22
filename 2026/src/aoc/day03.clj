(ns aoc.day03
  (:require [aoc.util :as util])
  (:require [clojure.string :as str])
  (:require [clojure.set :as sets]))

(defn tile? [tiles point] (contains? tiles point))

(defn all-tiles? [tiles points]
  (every? (fn [point] (tile? tiles point)) points))

(defn square-at? [tiles point size]
  (let [[y, x] point
        corners [[y x]
                 [(+ y size) x]
                 [y (+ x size)]
                 [(+ y size) (+ x size)]]]

    (every? (fn [corner] (tile? tiles corner)) corners)))

(defn count-squares-at [tiles max point]
  (count (filter #(square-at? tiles point %) (range 1 max))))

(defn points-in-rotation [point size rot]
  (let [[y x] point]
    #{[y (+ x rot)]
      [(+ y rot) (+ x size)]
      [(- (+ y size) rot) x]
      [(+ y size) (- (+ x size) rot)]}))

(defn find-squares-with-rotation-at [tiles max point]
  (set (filter
        #(all-tiles? tiles %)
        (map
         #(points-in-rotation point (first %) (last %))
         (for [rot (range 0 (- max 1))
               size (range 1 max)] [size rot])))))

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
      #(count-squares-at tiles (max width height) %)
      (filter (fn [tile] (tile? tiles tile)) tiles)))))

(defn part2 [input]
  (let [[height width tiles] (parse-grid input)
        points (util/grid-points height width)
        result (reduce
                sets/union
                #{}
                (map #(find-squares-with-rotation-at tiles (max width height) %) points))]
    (count result)))

