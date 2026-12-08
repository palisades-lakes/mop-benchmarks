(set! *warn-on-reflection* true)
(set! *unchecked-math* :warn-on-boxed)
;;----------------------------------------------------------------
(ns mop.delaunay.triangle.frame
  {:doc     "Use JavaFX to display a delaunay triangulation."
   :author  "palisades dot lakes at gmail dot com"
   :version "2026-12-04"}

  (:require [mop.delaunay :as md])
  (:import
   [java.util Collection]
   [javafx.scene Group]
   [mop.java.geometry.delaunay Util]
   [mop.java.geometry.euclidean BoundingBoxD2]
   [mop.java.jfx JfxWorld]))
;;----------------------------------------------------------------
;; call mvn -q -DskipTests=true install && cljfx src\scripts\clojure\mop\delaunay\triangle\frame.clj
;;----------------------------------------------------------------
(defn make-world []
  (let [frame (Util/triangleFrame (BoundingBoxD2. 0 1 0 1))
        builders (map (fn [maker] (maker frame)) md/builder-makers)
        children (map #(md/jfx-edges % {} #{}) builders)
        group (Group. ^Collection children)]
    (.setId group "triangle-frame")
    group))
;;----------------------------------------------------------------
(System/setProperty "glass.win.uiScale" "1")
(JfxWorld/setWorldBuilder make-world)
(JfxWorld/launch JfxWorld (make-array String 0))
