package restfulPetStore.api.core;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

public class RetryOn5xxFilter implements Filter {

	private final int retries;

	public RetryOn5xxFilter(int retries) {
		this.retries = retries;
	}

	@Override
	public Response filter(FilterableRequestSpecification req, FilterableResponseSpecification res, FilterContext ctx) {
		Response r = ctx.next(req, res);
		int left = retries;
		while (left-- > 0 && r.getStatusCode() >= 500) {
			r = ctx.next(req, res);
		}
		return r;
	}
}
