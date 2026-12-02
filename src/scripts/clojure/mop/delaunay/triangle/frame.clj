(set! *warn-on-reflection* true)
(set! *unchecked-math* :warn-on-boxed)
;;----------------------------------------------------------------
(ns mop.delaunay.triangle.frame
  {:doc     "Use JavaFX to display a delaunay triangulation."
   :author  "palisades dot lakes at gmail dot com"
   :version "2026-12-01"}

  (:require [mop.delaunay :as md])
  (:import
   [java.util Collection]
   [javafx.scene Group]
   [mop.java.geometry.delaunay Util]
   [mop.java.geometry.euclidean VectorD2]
   [mop.java.jfx JfxWorld]))
;;----------------------------------------------------------------
;; mvn -q -DskipTests=true install & cljfx src\scripts\clojure\mop\delaunay\triangle\frame.clj
;;----------------------------------------------------------------
(defn make-world []
  (let [p0 (VectorD2. -1.0 -1.0)
        p1 (VectorD2.  2.0 -1.0)
        p2 (VectorD2.  0.5, 3.0)
        frame (Util/triangleFrame p0 p1 p2)
        builders (map (fn [maker] (maker frame)) md/builder-makers)
        children (map #(md/jfx-edges % {} #{}) builders)
        group (Group. ^Collection children)]
    (.setId group "triangle-frame")
    group))
;;----------------------------------------------------------------
(System/setProperty "glass.win.uiScale" "1")
(JfxWorld/setWorldBuilder make-world)
(JfxWorld/launch JfxWorld (make-array String 0))
