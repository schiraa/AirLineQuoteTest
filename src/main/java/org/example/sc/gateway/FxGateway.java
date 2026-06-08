package org.example.sc.gateway;
import io.vertx.core.*;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.client.WebClient;
import org.example.sc.constants.Constants;
import org.example.sc.models.ApiException;
import org.example.sc.verticles.HttpServerVerticle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FxGateway {

	private static final Logger log =
			LoggerFactory.getLogger(FxGateway.class);
	private final int portNo;
	private final WebClient client;

		public FxGateway(Vertx vertx,int portNo) {
			this.client = WebClient.create(vertx);
			this.portNo = portNo;
		}

		public Future<Double> getFxRate(String currency) {
			Promise<Double> promise = Promise.promise ();
			callFxApi (currency, 0, promise);
			return promise.future();
		}

		private void callFxApi(String currency, int count, Promise<Double> promise) {
			int attempt = count + 1;
			log.info("Calling FX API. Attempt {} of 3. Currency={}", attempt, currency);
			client.get(portNo, Constants.HOST, Constants.FX_URI+"?from="+currency +"&to=EUR")
					.timeout(2000)
					.send(ar -> {
						if (ar.succeeded() && ar.result ().statusCode () == 200) {
							JsonObject body = ar.result().bodyAsJsonObject();
							log.info("FX API call successful on attempt {}. Currency={}",
									attempt, currency);
							promise.complete(body.getDouble("rate"));
						} else if (count < 2) {
							callFxApi (currency, count + 1, promise);
						} else {
							if (ar.succeeded()) {
								var resp = ar.result();
								promise.fail(new ApiException(resp.statusCode(), "FX_API_ERROR", resp.bodyAsString()));
							} else {
								promise.fail(new ApiException(500, "FX_GATEWAY_TIMEOUT", ar.cause().getMessage()));
							}
						}
					});
		}
	}

