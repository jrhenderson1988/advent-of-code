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

(defn total-neighbours [id connections] (count (get connections id)))
(defn edge? [id connections] (= 3 (total-neighbours id connections)))
(defn corner? [id connections] (= 2 (total-neighbours id connections)))
(defn edge-or-corner? [id connections] (or (edge? id connections) (corner? id connections)))
(defn inner? [id connections] (= 4 (total-neighbours id connections)))

(defn find-corners [connections]
  (filter #(corner? % connections) (keys connections)))

(defn next-edge-or-corner [node prev connections]
  (let [adjacent (get connections node)
        next-nodes (filter #(and (edge-or-corner? % connections) (not= % prev)) adjacent)]
    (if (not= 1 (count next-nodes))
      (throw (ex-info "Expected exactly 1 next edge or corner node" {:next-node next-nodes}))
      (first next-nodes))))

(defn trace-line [corner first-neighbour connections]
  (loop [path [corner first-neighbour]]
    (if (corner? (last path) connections)
      path
      (recur
       (conj
        path
        (next-edge-or-corner
         (last path)
         (nth path (- (count path) 2))
         connections))))))

(defn find-connected-corners [corner connections]
  (map
   (fn [n] (last (trace-line corner n connections)))
   (get connections corner)))

(defn line-between-corners [a b connections]
  (first
   (filter
    (fn [path] (= b (last path)))
    (map
     (fn [n] (trace-line a n connections))
     (get connections a)))))

(defn unmapped-neighbour [node coords connections]
  (let [unmapped-neighbours (filter (fn [n] (not (contains? coords n))) (get connections node))]
    (if (> 1 (count unmapped-neighbours))
      (throw (ex-info "Node has multiple unmapped neighbours" {:node node :neighbours unmapped-neighbours}))
      (first unmapped-neighbours))))

(defn fill-internal-coordinates [coords top-left top-right bottom-left bottom-right connections]
  ;; since the outer square is filled in, we can fill the rest of the grid row by row
  ;; if we start at the top row, the first edge point (non corner) we know that it's only missing 
  ;;  one neighbour from the coords map - the one below, since both left and right are accounted for
  ;; that one missing point is the only remaining neighbour and it should be placed at (x, y+1) from
  ;;  the top row coordinate
  ;; as we're placing each point in its position by assigning it a coordinate, we can verify that 
  ;;  it's in the correct place by checking the points around it, i.e. to the left to make sure that
  ;;  it's a valid neighbour. Not only that, the point to the left now has all its neighbours filled
  (let [top-line (line-between-corners top-left top-right connections)
        left-line (line-between-corners top-left bottom-left connections)
        width (count top-line)
        height (count left-line)
        line-above (drop-last (rest top-line))
        ;;
    ;; (println line-above)
    ;; (println (map (fn [n] (get connections n)) line-above))
    ;; (println coords)
    ;; (println (map (fn [n] (unmapped-neighbour n coords connections)) line-above))

        coords (loop [[coords line] [coords line-above]]
                 (if (= (count coords) (count connections))
                   coords
                   (let [new-line (map
                                   (fn [node-above] (unmapped-neighbour node-above coords connections))
                                   line)
                         new-coords (reduce
                                     (fn [acc i]
                                       (let [node-above (nth line i)
                                             node (nth new-line i)
                                             [above-x above-y] (get acc node-above)
                                             new-coord [above-x (+ 1 above-y)]]
                                        ;;  (println "node" node "above" node-above "above coords" above-x "," above-y "new coord" new-coord "mapped" (keys acc))
                                         (assoc acc node new-coord)))
                                     coords
                                     (range 0 (count new-line)))]
                    ;;  (println new-line)
                    ;;  (println "line" line "new-line" new-line "coords count" (count coords) "conn count" (count connections))
                     (recur [new-coords new-line]))))

;; note - we need to keep track of the numbers of each line as we go down
        ;; go along top line, get its only unmapped neighbour, and that gives us our next line down
        ;; we map coordinates as we go
        ]
    coords))

(defn fill-edge-coordinates [top-left top-right bottom-left bottom-right connections]
  (let [top-line (line-between-corners top-left top-right connections)
        left-line (line-between-corners top-left bottom-left connections)
        bottom-line (line-between-corners bottom-left bottom-right connections)
        right-line (line-between-corners top-right bottom-right connections)
        width (count top-line)
        height (count left-line)]
    (as-> {} coords
      (reduce (fn [acc x] (assoc acc (nth top-line x) [x 0])) coords (range 0 width))
      (reduce (fn [acc y] (assoc acc (nth left-line y) [0 y])) coords (range 0 height))
      (reduce (fn [acc x] (assoc acc (nth bottom-line x) [x (- height 1)])) coords (range 0 height))
      (reduce (fn [acc y] (assoc acc (nth right-line y) [(- width 1) y])) coords (range 0 height)))))

(defn map-coords [top-left top-right bottom-left bottom-right connections]
  (fill-internal-coordinates
   (fill-edge-coordinates top-left top-right bottom-left bottom-right connections)
   top-left
   top-right
   bottom-left
   bottom-right
   connections))

;; rotate
;; transform / move
;; flip
;; lined-up-with-targets?

(defn lined-up? [coords id1-target id2-target id3-target]
  (and
   (and
    (= id1-target (get coords 1))
    (= id2-target (get coords 2)))
   (= id3-target (get coords 3))))

(defn move [coords offset-x offset-y]
  (update-vals coords (fn [[x y]] [(+ offset-x x) (+ offset-y y)])))

(defn flip [coords should-flip?]
  (if (= false should-flip?)
    coords
    (let [max-x (reduce (fn [acc v] (max acc v)) (map first (vals coords)))]
      (update-vals
       coords
       (fn [[x y]]
         [(- max-x x) y])))))

(defn rotate-once [coords size]
  (update-vals coords (fn [[x y]] [(- (- size 1) y) x])))

(defn rotate [coords rotations]
  (let [width (reduce (fn [acc v] (max acc v)) (map first (vals coords)))]
    (reduce
     (fn [acc _] (rotate-once coords width))
     coords
     (range 0 rotations))))

(defn transform [coords transformation id1-target]
  (let [[should-flip? rotations] transformation
        transformed (rotate (flip coords should-flip?) rotations)
        [id1-x id1-y] (get transformed 1)
        [target-x target-y] id1-target
        delta-x (- target-x id1-x)
        delta-y (- target-y id1-y)
        transformed-and-moved (move transformed delta-x delta-y)]
    ;; (println transformed-and-moved)
    transformed-and-moved))

(defn orient [coords id1-target id2-target id3-target]
  (let [transformations [[false 0] [false 1] [false 2] [false 3] [true 0] [true 1] [true 2] [true 3]]]
    (first (filter #(lined-up? % id1-target id2-target id3-target) (map #(transform coords % id1-target) transformations))))
  ;; transform to align with 1:
  ;; apply the following transformations and check if all targets match
    ;; rotate 90 
    ;; rotate 180
    ;; rotate 270
    ;; flip && no rotation
    ;; flip && rotate 90
    ;; flip && rotate 180
    ;; flip && rotate 270
  ;; once we have a matching transform
  )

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

;; --- approach
;; - find corners
;; - find the edges between each corner
;; - pick one corner as the top left (0, 0) and a neighbouring corner (directly connected) as top right (w, 0)
;; - pick the other neighbouring corner of top left and make that bottom left (0, n) and the last one as bottom right (w, h)
;; - start plotting a grid, working down from the edge line at the top downwards
;;   - grid should be represented as a map of id -> coordinate
;; - when all coordinates have been plotted, find ID 1 and transform the grid to align with its target coordinate
;; - then we find ID 2 and ID 3 after transforming the grid
;;   - if ID 2 and ID 3 coords don't line up with the values we expect
;;     - we can rotate the grid 90 degrees (perhaps take the original 0,0 potition, rotate them and then align ID 1 again)
;;     - continue rotating the grid until all 3 coordinates line up
;;     - if the 3 target coordinates never line up flip the grid along one axis and try again, rotating up to 3 more times
;;     - if we don't find an alignment that works throw an error
;; - finally, once our 3 target coords line up get our target ID's coordinates and return them as the answer
(defn part2-target [input id1-coord id2-coord id3-coord target-id]
  (let [connections (build-connections (parse-input input))
        corners (find-corners connections)]
    (let [top-left (first corners)
          [bottom-left top-right] (find-connected-corners top-left connections)
          bottom-right (last (sets/difference (set corners) #{top-left top-right bottom-left}))
          coords (map-coords top-left top-right bottom-left bottom-right connections)
          oriented (orient coords id1-coord id2-coord id3-coord)

          ;;
          ]
      ;; (println top-left top-right bottom-left bottom-right)
      ;; (println (rotate coords 0))
      ;; (println (rotate coords 1))
      ;; (println "---" (get oriented target-id))
      ;;
      (get oriented target-id))))

;; 4--9--2
;; |  |  |
;; 1--6--5
;; |  |  |
;; 3--8--7
(defn part2 [input] (part2-target input [47 30] [29 59] [56 35] 2026))