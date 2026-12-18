(ns aoc.day01
  (:require [aoc.util :as util]))

(defn int-per-line [input]
  (map #(Integer/parseInt %) (util/lines input)))

(defn occurrences [ints]
  (reduce
   (fn [acc, n]
     (assoc acc n (inc (get acc n 0))))
   {}
   ints))

(defn part1 [input]
  (reduce
   *
   (map first
        (take-last
         3
         (sort-by
          second
          (seq
           (occurrences
            (int-per-line input))))))))

(defn part2 [input]
  (reduce
   *
   (map first
        (take
         3
         (sort-by
          second
          (seq
           (occurrences
            (int-per-line input))))))))