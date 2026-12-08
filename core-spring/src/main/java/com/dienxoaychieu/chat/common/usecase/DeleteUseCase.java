package com.dienxoaychieu.chat.common.usecase;

public interface DeleteUseCase<T, R> {
    T delete(R request);
}
