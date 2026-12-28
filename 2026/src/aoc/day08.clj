(ns aoc.day08
  (:require [aoc.util :as util])
  (:require [clojure.string :as str])
  (:require [clojure.set :as sets]))

(defn parse-input [input]
  (let [regex #"Seed:\s*(.*)\s*Password\sstart:\s*(.*)\s*Password\slength:\s*(.*)"
        matches (vec (re-matches regex input))
        [seed start length] (rest matches)]
    [seed (util/to-int start) (util/to-int length)]))

(defn derive-next-seed [seed n]
  (let [sub (subs seed (- n 1) (- (+ n n) 1))
        reversed (apply str (reverse sub))
        derived (str seed reversed)]
    ;; (println seed "+" n "=" derived)
    derived))

(defn find-password [specification]
  (let [[seed start length] specification
        min-length-required (+ start length)
        derived-seed (loop [[s n] [seed 1]]
                       (if (>= (count s) min-length-required)
                         s
                         (recur [(derive-next-seed s n) (+ n 1)])))
        password (subs derived-seed (- start 1) (- (+ start length) 1))]
    password))

(defn part1 [input]
  (find-password (parse-input input)))

(defn part2 [input] nil)