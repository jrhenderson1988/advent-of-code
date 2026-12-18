(ns aoc.day01-test
  (:require [clojure.test :refer [deftest is]]
            [aoc.day01 :as day01]))

(def sample-input
  "57
57
55
57
76
78
57
45
43
78
43
76
43
78
57
45
57
76
43
43
76
")

(deftest part1-test
  (is (= 186276 (day01/part1 sample-input))))

(deftest part2-test
  (is (= 193050 (day01/part2 sample-input))))