package me.cortex.voxy.client.iris;

import me.cortex.voxy.client.core.gl.GlTexture;
import net.irisshaders.iris.backend.IrisImage;
import net.irisshaders.iris.gl.sampler.GlSampler;
import net.irisshaders.iris.gl.sampler.SamplerHolder;
import net.irisshaders.iris.gl.texture.TextureType;
import net.irisshaders.iris.pipeline.IrisRenderingPipeline;

import java.nio.ByteBuffer;
import java.util.function.Supplier;

public class VoxySamplers {
    private static final class VoxyDepthImage implements IrisImage {
        private final Supplier<GlTexture> textureSupplier;

        private VoxyDepthImage(Supplier<GlTexture> textureSupplier) {
            this.textureSupplier = textureSupplier;
        }

        @Override
        public TextureType getType() {
            return TextureType.TEXTURE_2D;
        }

        @Override
        public int getWidth() {
            var dt = this.textureSupplier.get();
            return dt == null ? 1 : dt.getWidth();
        }

        @Override
        public int getHeight() {
            var dt = this.textureSupplier.get();
            return dt == null ? 1 : dt.getHeight();
        }

        @Override
        public int getDepth() {
            return 1;
        }

        @Override
        public long getView() {
            var dt = this.textureSupplier.get();
            return dt == null ? 0 : dt.id;
        }

        @Override
        public void upload(ByteBuffer pixels) {
        }

        @Override
        public void clear() {
        }

        @Override
        public void close() {
        }
    }

    public static void addSamplers(IrisRenderingPipeline pipeline, SamplerHolder samplers) {
        var patchData = ((IGetVoxyPatchData)pipeline).voxy$getPatchData();
        if (patchData != null) {
            String[] opaqueNames = new String[]{"vxDepthTexOpaque"};
            String[] translucentNames = new String[]{"vxDepthTexTrans"};

            IrisImage opaqueImage = new VoxyDepthImage(() -> {
                var pipeData = ((IGetIrisVoxyPipelineData)pipeline).voxy$getPipelineData();
                if (pipeData == null || pipeData.thePipeline == null) {
                    return null;
                }
                return pipeData.thePipeline.fb.getDepthTex();
            });

            IrisImage translucentImage = new VoxyDepthImage(() -> {
                var pipeData = ((IGetIrisVoxyPipelineData)pipeline).voxy$getPipelineData();
                if (pipeData == null || pipeData.thePipeline == null) {
                    return null;
                }
                return pipeData.thePipeline.fbTranslucent.getDepthTex();
            });

            samplers.addTextureSampler(
                    new SamplerHolder.TextureBinding("voxy:vxDepthTexOpaque", null, () -> GlSampler.NEAREST, null, () -> opaqueImage),
                    false,
                    opaqueNames
            );

            samplers.addTextureSampler(
                    new SamplerHolder.TextureBinding("voxy:vxDepthTexTrans", null, () -> GlSampler.NEAREST, null, () -> translucentImage),
                    false,
                    translucentNames
            );
        }
    }
}
