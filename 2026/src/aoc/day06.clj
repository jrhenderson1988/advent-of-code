(ns aoc.day06
  (:require [aoc.util :as util])
  (:require [clojure.string :as str])
  (:require [clojure.set :as sets]))

(defn parse-line [line]
  (let [[id, rest] (str/split line #"\-")
        neighbours (str/split rest #",")]
    [(util/to-int id) (map util/to-int neighbours)]))

(defn add-connections [acc id neighbours]
  (reduce
   (fn [acc neighbour]
     (assoc acc neighbour (sets/union #{id} (get acc neighbour #{}))))
   (assoc
    acc
    id
    (sets/union
     (set neighbours)
     (get acc id #{})))
   neighbours))

(defn build-connections [mappings]
  (reduce
   (fn [acc mapping]
     (let [[id neighbours] mapping]
       (add-connections acc id neighbours)))
   {}
   mappings))

(defn find-corners [connections]
  (map
   #(first %)
   (filter (fn [[id neighbours]] (= 2 (count neighbours))) connections)))

(defn all-neighbours [nodes connections]
  (reduce sets/union (map (fn [n] (get connections n)) nodes)))

(defn new-distance [distances node new-dist]
  (min new-dist (get distances node new-dist)))

(defn update-distance [distances node new-dist]
  (assoc distances node (new-distance distances node new-dist)))

(defn explore [start connections]
  (loop [[queue distances dist] [#{start} {} -1]]
    (do
      (if (= (count distances) (count connections))
        distances
        (let [state [#{start} {} -1]
              new-dist (+ dist 1)
              new-queue (all-neighbours queue connections)
              new-distances (reduce (fn [acc n] (update-distance acc n new-dist)) distances queue)
              new-state [new-queue new-distances new-dist]]
          (recur new-state))))))

(defn combine [a b] (merge-with (fn [a b] (min a b)) a b))

(defn parse-input [input]
  (map (fn [line] (parse-line line)) (util/lines input)))

;; --- approach
;; (explore) search from each corner to find the shortest distance to every point
;; (combine) for every point, find the shortest distance from ANY corner
;; (find) the point with the largest distance is our answer
(defn part1 [input]
  (let [connections (build-connections (parse-input input))
        corners (find-corners connections)
        distances (reduce combine (map (fn [corner]  (explore corner connections)) corners))]
    (first
     (last
      (sort-by
       (fn [[_ dist]] dist)
       (seq distances))))))

(defn part2 [input] nil)