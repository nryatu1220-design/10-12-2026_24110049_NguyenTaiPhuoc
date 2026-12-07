package vn.iotstar.config;

import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import vn.iotstar.exception.ApiException;

/** Hiển thị thông báo lỗi nghiệp vụ (ApiException) cho client GraphQL thay vì INTERNAL_ERROR. */
@Component
public class GraphQlExceptionResolver extends DataFetcherExceptionResolverAdapter {
    @Override
    protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {
        if (ex instanceof ApiException api) {
            ErrorType type = api.getStatus().value() == 404 ? ErrorType.NOT_FOUND : ErrorType.BAD_REQUEST;
            return GraphqlErrorBuilder.newError(env).errorType(type).message(api.getMessage()).build();
        }
        return null;
    }
}
