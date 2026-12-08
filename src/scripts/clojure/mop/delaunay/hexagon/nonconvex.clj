(set! *warn-on-reflection* true)
(set! *unchecked-math* :warn-on-boxed)
;;----------------------------------------------------------------
(ns mop.delaunay.hexagon.nonconvex
  {:doc     "Use JavaFX to display a delaunay triangulation."
   :author  "palisades dot lakes at gmail dot com"
   :version "2026-12-04"}

  (:require
   [mop.delaunay :as md])
  (:import
   [java.util Collection]
   [javafx.scene Group]
   [mop.java.geometry.delaunay Util]
   [mop.java.geometry.euclidean BoundingBoxD2 VectorD2]
   [mop.java.jfx JfxWorld]))
;;----------------------------------------------------------------
;; call mvn -q -DskipTests=true install && cljfx src\scripts\clojure\mop\delaunay\hexagon\nonconvex.clj
;;----------------------------------------------------------------
(defn make-world []
  (let [sites (Util/siteMap #{(VectorD2. 0.5 0.25)
                              (VectorD2. 0.5 0.75)
                              (VectorD2. 0.25 0.5)
                              (VectorD2. 0.75 0.5)
                              (VectorD2. 0.25 0.2)
                              (VectorD2. 0.75 0.2)})
        frame (Util/hexagonFrame (BoundingBoxD2. 0.0 1.0 0.0 1.0))
        exclude (.vertices (.cmplx frame))
        builders (map (fn [maker] (maker frame)) md/builder-makers)
        children (map #(md/jfx-edges % sites exclude) builders)
        group (Group. ^Collection children)]
    (.setId group "hexagon-nonconvex")
    group))
;;----------------------------------------------------------------
(System/setProperty "glass.win.uiScale" "1")
(JfxWorld/setWorldBuilder make-world)
(JfxWorld/launch JfxWorld (make-array String 0))
