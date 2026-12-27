(ns aoc.day07
  (:require [aoc.util :as util])
  (:require [clojure.string :as str])
  (:require [clojure.set :as sets]))

(declare resolve-id)

;; at simply returns the coordinates
(defn resolve-at [[x y] instructions] [x y])

;; between resolves a and resolves b and then finds the mid point between them
(defn resolve-between [[a b] instructions]
  (let [[ax ay] (resolve-id a instructions)
        [bx by] (resolve-id b instructions)]
    [(quot (+ ax bx) 2) (quot (+ ay by) 2)]))

;; from offsets the coordinates found by resolving the other
(defn resolve-from [[dx dy other] instructions]
  (let [[x y] (resolve-id other instructions)]
    [(+ dx x) (+ dy y)]))

(defn resolve-id [id instructions]
  (let [instruction (get instructions id)
        [type & args] instruction]
    (case type
      :between (resolve-between (vec args) instructions)
      :at (resolve-at (vec args) instructions)
      :from (resolve-from (vec args) instructions)
      nil)))

(defn parse-at [rest]
  (let [[_ x y] (vec (re-matches #"at (\d+),(\d+)" rest))]
    [:at (util/to-int x) (util/to-int y)]))

(defn parse-between [rest]
  (let [[_ a b] (vec (re-matches #"between ([A-Za-z]+) and ([A-Za-z]+)" rest))]
    [:between a b]))

(defn parse-from [rest]
  (let [[_ x y o] (vec (re-matches #"([+-]?\d+),([+-]?\d+) from ([A-Za-z]+)" rest))]
    [:from (util/to-int x) (util/to-int y) o]))

(defn parse-line [line]
  (let [parts (str/split line #" is ")
        [id rest] parts
        rule (cond
               (str/starts-with? rest "at") (parse-at rest)
               (str/starts-with? rest "between") (parse-between rest)
               (or (str/starts-with? rest "+") (str/starts-with? rest "-")) (parse-from rest)
               :else nil)]
    [id rule]))

(defn parse-input [input]
  (into {} (map parse-line (util/lines input))))

(defn part1 [input]
  (let [[x y] (resolve-id "SHOVEL" (parse-input input))]
    (str x "," y)))

;; Looks to be some form of maths voodoo going on. X isn't a value defined in the input
;; as having instructions on how to find it, but it does appear in the input as an 
;; argument. To find X we're probably going to have to find out other values and look to
;; sub them in and infer it. Starting to feel like some sort of algebra or SAT solving 
;; is needed here. Too much maths for me for now.
(defn part2 [input] "TODO")
