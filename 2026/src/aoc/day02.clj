(ns aoc.day02
  (:require [aoc.util :as util])
  (:require [clojure.string :as str])
  (:require [clojure.set :as sets]))

(def steps "roygbv")

(defn position [c] (str/index-of steps c))

(defn curr [state] (first state))

(defn dist [state] (last state))

(defn distance-between [a b]
  (let [pos_a (position a)
        pos_b (position b)]
    (if (< pos_a pos_b)
      (- pos_b pos_a)
      (- pos_b (- pos_a (count steps))))))

(defn occurrences [input]
  (reduce
   (fn [acc, n]
     (assoc acc n (inc (get acc n 0))))
   {}
   (seq input)))

(defn furthest-waypoint [curr, candidates]
  (first
   (last
    (sort-by
     (fn [v] (last v))
     (map
      (fn [candidate] [candidate (distance-between curr candidate)])
      (seq candidates))))))

(defn part1 [input]
  (dist
   (reduce
    (fn [state, next]
      [next, (+ (distance-between (curr state) next) (dist state))])
    [\r, 0]
    input)))

(defn part2 [input]
  (let [counts (occurrences input)]
    (nth
     (reduce
      (fn [acc _]
        (let [[curr, dist, counts] acc
              [furthest, furthest-count] (apply max-key (fn [item] (distance-between curr (first item))) counts)
              furthest-dist (distance-between curr furthest)
              new-dist (+ dist (+ furthest-dist (* (- furthest-count 1) 6)))
              new-counts (disj counts [furthest furthest-count])]
          [furthest new-dist new-counts]))
      [\r 0 (set counts)]
      (range (count counts))) 1)))