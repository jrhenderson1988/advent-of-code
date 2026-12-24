(ns aoc.day06-test
  (:require [clojure.test :refer [deftest is]]
            [aoc.day06 :as day06]))

(def sample-input
  "7-8
6-9,8
1-4,6
5-7,6,2
9-2,4
3-1
8-3")

(deftest part1-test
  (is (= 6 (day06/part1 sample-input))))

;; (deftest part2-test
;;   (is (= 35332647 (day06/part2 sample-input))))