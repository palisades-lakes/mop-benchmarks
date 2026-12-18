50(set! *warn-on-reflection* true)
(set! *unchecked-math* :warn-on-boxed)
;;----------------------------------------------------------------
(ns mop.delaunay.triangle.three
  {:doc     "Use JavaFX to display a delaunay triangulation."
   :author  "palisades dot lakes at gmail dot com"
   :version "2026-12-17"}

  (:require
   [mop.delaunay :as md])
  (:import
   [java.util List]
   [mop.java.geometry.delaunay Util]
   [mop.java.geometry.euclidean BoundingBoxD2 VectorD2]
   [mop.java.jfx JfxWorld]))
;;----------------------------------------------------------------
;; call mvn -q install && cljfx src\scripts\clojure\mop\delaunay\triangle\three.clj
;;----------------------------------------------------------------
(defn make-world []
  (let [^List points [(VectorD2. 0.25 0.50)
                      (VectorD2. 0.50 0.25)
                      (VectorD2. 0.75 0.75)]
        frame (Util/triangleFrame (BoundingBoxD2. 0 1 0 1))]
    (md/make-world "triangle-three" points frame)))
;;----------------------------------------------------------------
(System/setProperty "glass.win.uiScale" "1")
(JfxWorld/setWorldBuilder make-world)
(JfxWorld/launch JfxWorld (make-array String 0))
