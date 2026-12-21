import React from 'react';
import {
  codegenNativeComponent,
  codegenNativeCommands,
  type CodegenTypes,
  type HostComponent,
  type ViewProps,
} from 'react-native';

export type CameraFacing = 'back' | 'front';

export type CameraFlash = 'off' | 'on' | 'auto';

export type CameraReadyEvent = {
  cameraId: string;
};

export type PhotoCapturedEvent = {
  uri: string;
  path: string;
  fileName: string;
  size: CodegenTypes.Int32;
};

export type CameraErrorEvent = {
  code: string;
  message: string;
};

export interface NativeProps extends ViewProps {
  facing?: CodegenTypes.WithDefault<CameraFacing, 'back'>;
  flash?: CodegenTypes.WithDefault<CameraFlash, 'off'>;

  jpegQuality?: CodegenTypes.WithDefault<CodegenTypes.Float, 95>;

  onCameraReady?: CodegenTypes.DirectEventHandler<CameraReadyEvent>;

  onPhotoCaptured?: CodegenTypes.DirectEventHandler<PhotoCapturedEvent>;

  onError?: CodegenTypes.DirectEventHandler<CameraErrorEvent>;
}

interface NativeCommands {
  takePicture: (
    viewRef: React.ComponentRef<HostComponent<NativeProps>>
  ) => void;
}

export const Commands = codegenNativeCommands<NativeCommands>({
  supportedCommands: ['takePicture'],
});

const NativeCameraView = codegenNativeComponent<NativeProps>(
  'LiteCameraView'
) as HostComponent<NativeProps>;

export default NativeCameraView;
