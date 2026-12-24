package com.habibahdev.docsia.cucumber;

import com.habibahdev.docsia.documentation.entity.Chunk;

public class ScenarioContext {

  private ScenarioContext() {}

  static float[] axis(int index) {
    float[] vector = new float[Chunk.EMBEDDING_DIMENSION];
    vector[index] = 1f;
    return vector;
  }
}
