(ns aoc.day02
  (:require [aoc.util :as util])
  (:require [clojure.string :as str]))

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

(defn part1 [input]
  (dist
   (reduce
    (fn [state, next]
      [next, (+ (distance-between (curr state) next) (dist state))])
    [\r, 0]
    input)))

(defn part2 [input] nil)
