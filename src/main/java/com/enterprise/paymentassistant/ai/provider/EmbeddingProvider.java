
package com.enterprise.paymentassistant.ai.provider;

public interface EmbeddingProvider {

    double[] embed(String text);
}
