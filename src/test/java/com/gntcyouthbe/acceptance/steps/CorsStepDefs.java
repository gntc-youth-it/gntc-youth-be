package com.gntcyouthbe.acceptance.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.gntcyouthbe.acceptance.support.api.CorsApi;
import com.gntcyouthbe.acceptance.support.context.World;
import io.cucumber.java.ko.그러면;
import io.cucumber.java.ko.만일;

public class CorsStepDefs {

    private static final String ALLOW_ORIGIN = "Access-Control-Allow-Origin";
    private static final String ALLOW_CREDENTIALS = "Access-Control-Allow-Credentials";
    private static final String ALLOW_METHODS = "Access-Control-Allow-Methods";
    private static final String ALLOW_HEADERS = "Access-Control-Allow-Headers";

    private final World world;
    private final CorsApi corsApi;

    public CorsStepDefs(World world, CorsApi corsApi) {
        this.world = world;
        this.corsApi = corsApi;
    }

    @만일("{string}에서 남은 보물 개수를 본다")
    public void 에서_남은_보물_개수를_본다(String origin) {
        world.response = corsApi.get(origin, "/treasure");
    }

    @만일("{string}에서 보물을 뽑는다")
    public void 에서_보물을_뽑는다(String origin) {
        world.response = corsApi.post(origin, "/treasure/draw");
    }

    @만일("{string}에서 마스터가 보물 상자를 본다")
    public void 에서_마스터가_보물_상자를_본다(String origin) {
        world.response = corsApi.get(origin, "/admin/treasure", world.authToken);
    }

    @만일("{string}에서 성전 목록을 본다")
    public void 에서_성전_목록을_본다(String origin) {
        world.response = corsApi.get(origin, "/churches");
    }

    @만일("{string}의 브라우저가 {string}에 {string}와 {string} 헤더를 보내도 되는지 묻는다")
    public void 브라우저가_보내도_되는지_묻는다(String origin, String path, String method, String requestHeader) {
        world.response = corsApi.preflight(origin, path, method, requestHeader);
    }

    @그러면("모든 사이트에 응답을 허용한다")
    public void 모든_사이트에_응답을_허용한다() {
        assertThat(world.response.header(ALLOW_ORIGIN)).isEqualTo("*");
    }

    @그러면("{string}에만 응답을 허용한다")
    public void 에만_응답을_허용한다(String origin) {
        assertThat(world.response.header(ALLOW_ORIGIN)).isEqualTo(origin);
    }

    @그러면("어느 사이트에도 응답을 허용하지 않는다")
    public void 어느_사이트에도_응답을_허용하지_않는다() {
        assertThat(world.response.header(ALLOW_ORIGIN)).isNull();
    }

    @그러면("쿠키를 받는다고 알린다")
    public void 쿠키를_받는다고_알린다() {
        assertThat(world.response.header(ALLOW_CREDENTIALS)).isEqualTo("true");
    }

    @그러면("쿠키를 받는다고 알리지 않는다")
    public void 쿠키를_받는다고_알리지_않는다() {
        assertThat(world.response.header(ALLOW_CREDENTIALS)).isNull();
    }

    @그러면("허용하는 메서드에 {string}가 있다")
    public void 허용하는_메서드에_가_있다(String method) {
        assertThat(world.response.header(ALLOW_METHODS)).isNotNull();
        assertThat(world.response.header(ALLOW_METHODS).split("\\s*,\\s*")).contains(method);
    }

    @그러면("허용하는 헤더에 {string}이 있다")
    public void 허용하는_헤더에_이_있다(String header) {
        assertThat(world.response.header(ALLOW_HEADERS)).isNotNull();
        assertThat(world.response.header(ALLOW_HEADERS).split("\\s*,\\s*")).anySatisfy(
                allowed -> assertThat(allowed).isEqualToIgnoringCase(header));
    }
}
