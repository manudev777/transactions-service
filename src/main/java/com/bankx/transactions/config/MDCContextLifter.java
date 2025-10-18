package com.bankx.transactions.config;

import org.jetbrains.annotations.NotNull;
import org.reactivestreams.Subscription;
import org.slf4j.MDC;
import reactor.core.CoreSubscriber;
import reactor.util.context.Context;
import reactor.util.context.ContextView;

public class MDCContextLifter<T> implements CoreSubscriber<T> {

    private final CoreSubscriber<? super T> actual;

    public MDCContextLifter(CoreSubscriber<? super T> actual) {
        this.actual = actual;
    }

    @Override
    public void onSubscribe(@NotNull Subscription s) {
        actual.onSubscribe(s);
    }

    @Override
    public void onNext(T t) {
        copyToMDC(actual.currentContext());
        actual.onNext(t);
    }

    @Override
    public void onError(Throwable t) {
        copyToMDC(actual.currentContext());
        actual.onError(t);
    }

    @Override
    public void onComplete() {
        copyToMDC(actual.currentContext());
        actual.onComplete();
    }

    @NotNull
    @Override
    public Context currentContext() {
        return actual.currentContext();
    }

    private void copyToMDC(ContextView contextView) {
        if (contextView == null) return;
        contextView.stream().forEach(e -> MDC.put(String.valueOf(e.getKey()), String.valueOf(e.getValue())));
    }
}
