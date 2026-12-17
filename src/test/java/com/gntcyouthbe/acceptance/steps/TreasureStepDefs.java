package com.gntcyouthbe.acceptance.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.gntcyouthbe.acceptance.support.api.TreasureApi;
import com.gntcyouthbe.acceptance.support.context.World;
import io.cucumber.java.ko.그러면;
import io.cucumber.java.ko.만일;
import io.cucumber.java.ko.먼저;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;

public class TreasureStepDefs {

    private final World world;
    private final TreasureApi treasureApi;
    private final JdbcTemplate jdbcTemplate;

    // 동시에 보낸 요청의 응답. 시나리오마다 새 인스턴스라 비워 둘 필요가 없다
    private final List<ExtractableResponse<Response>> refillResponses = new ArrayList<>();
    private final List<ExtractableResponse<Response>> drawResponses = new ArrayList<>();

    public TreasureStepDefs(World world, TreasureApi treasureApi, JdbcTemplate jdbcTemplate) {
        this.world = world;
        this.treasureApi = treasureApi;
        this.jdbcTemplate = jdbcTemplate;
    }

    @먼저("보물 상자가 아직 없다")
    public void 보물_상자가_아직_없다() {
        jdbcTemplate.update("DELETE FROM treasure_box");
    }

    @먼저("마스터가 보물 상자를 {int}개, 당첨 확률 {double}(으)로 채운다")
    public void 마스터가_보물_상자를_채운다(int remaining, double winProbability) {
        ExtractableResponse<Response> response = treasureApi.refill(world.authToken, bodyOf(remaining, winProbability));
        assertThat(response.statusCode()).isEqualTo(HttpStatus.OK.value());
    }

    @만일("사용자가 보물 상자를 {int}개, 당첨 확률 {double}(으)로 채우려 한다")
    public void 사용자가_보물_상자를_채우려_한다(int remaining, double winProbability) {
        world.response = treasureApi.refill(world.authToken, bodyOf(remaining, winProbability));
    }

    @만일("마스터가 보물 상자를 {string}(으)로 채우려 한다")
    public void 마스터가_보물_상자를_본문으로_채우려_한다(String body) {
        world.response = treasureApi.refill(world.authToken, body);
    }

    @만일("누군가 보물을 뽑는다")
    public void 누군가_보물을_뽑는다() {
        world.response = treasureApi.draw();
        assertThat(world.response.statusCode()).isEqualTo(HttpStatus.OK.value());
    }

    @그러면("뽑기 결과는 {string}이다")
    public void 뽑기_결과는_이다(String result) {
        assertThat(world.response.jsonPath().getString("result")).isEqualTo(result);
    }

    @그러면("남은 보물은 {int}개다")
    public void 남은_보물은_개다(int remaining) {
        ExtractableResponse<Response> status = treasureApi.getStatus();
        assertThat(status.statusCode()).isEqualTo(HttpStatus.OK.value());
        assertThat(status.jsonPath().getInt("remaining")).isEqualTo(remaining);
    }

    @만일("마스터가 보물 상자를 본다")
    public void 마스터가_보물_상자를_본다() {
        world.response = treasureApi.getBox(world.authToken);
    }

    @만일("로그인하지 않고 보물 상자를 본다")
    public void 로그인하지_않고_보물_상자를_본다() {
        world.response = treasureApi.getBoxWithoutAuth();
    }

    @그러면("보물 상자는 남은 {int}개, 당첨 확률 {double}, 뽑은 횟수 {int}번, 당첨 횟수 {int}번이다")
    public void 보물_상자_현황은(int remaining, double winProbability, int drawCount, int winCount) {
        assertThat(world.response.statusCode()).isEqualTo(HttpStatus.OK.value());
        assertThat(world.response.jsonPath().getInt("remaining")).isEqualTo(remaining);
        assertThat(world.response.jsonPath().getDouble("winProbability")).isEqualTo(winProbability);
        assertThat(world.response.jsonPath().getLong("drawCount")).isEqualTo(drawCount);
        assertThat(world.response.jsonPath().getLong("winCount")).isEqualTo(winCount);
    }

    // 채우기와 뽑기를 번갈아 넣고 한꺼번에 출발시킨다
    @만일("마스터가 보물 상자를 {int}개, 당첨 확률 {double}(으)로 {int}번 채우는 동안 누군가 보물을 {int}번 뽑는다")
    public void 채우는_동안_뽑는다(int remaining, double winProbability, int refills, int draws) throws Exception {
        String authToken = world.authToken;
        String body = bodyOf(remaining, winProbability);
        ExecutorService executor = Executors.newFixedThreadPool(refills + draws);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<ExtractableResponse<Response>>> refillFutures = new ArrayList<>();
        List<Future<ExtractableResponse<Response>>> drawFutures = new ArrayList<>();
        try {
            for (int i = 0; i < Math.max(refills, draws); i++) {
                if (i < refills) {
                    refillFutures.add(executor.submit(afterStart(start, () -> treasureApi.refill(authToken, body))));
                }
                if (i < draws) {
                    drawFutures.add(executor.submit(afterStart(start, treasureApi::draw)));
                }
            }
            start.countDown();
            for (Future<ExtractableResponse<Response>> future : refillFutures) {
                refillResponses.add(future.get(10, TimeUnit.SECONDS));
            }
            for (Future<ExtractableResponse<Response>> future : drawFutures) {
                drawResponses.add(future.get(10, TimeUnit.SECONDS));
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @그러면("채우기는 모두 성공한다")
    public void 채우기는_모두_성공한다() {
        assertThat(refillResponses).isNotEmpty()
                .extracting(ExtractableResponse::statusCode)
                .containsOnly(HttpStatus.OK.value());
    }

    @그러면("보물 상자의 뽑은 횟수와 당첨 횟수는 뽑기에서 {string}을 받은 수와 같다")
    public void 센_횟수는_받은_결과_수와_같다(String result) {
        assertThat(drawResponses).isNotEmpty()
                .extracting(ExtractableResponse::statusCode)
                .containsOnly(HttpStatus.OK.value());
        long received = drawResponses.stream()
                .filter(response -> result.equals(response.jsonPath().getString("result")))
                .count();

        ExtractableResponse<Response> box = treasureApi.getBox(world.authToken);
        assertThat(box.statusCode()).isEqualTo(HttpStatus.OK.value());
        assertThat(box.jsonPath().getLong("drawCount")).isEqualTo(received);
        assertThat(box.jsonPath().getLong("winCount")).isEqualTo(received);
    }

    private <T> Callable<T> afterStart(CountDownLatch start, Callable<T> request) {
        return () -> {
            start.await();
            return request.call();
        };
    }

    private String bodyOf(int remaining, double winProbability) {
        return "{\"remaining\": %d, \"winProbability\": %s}".formatted(remaining, winProbability);
    }
}
