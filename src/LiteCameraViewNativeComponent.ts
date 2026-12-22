import React from 'react';
import {
  codegenNativeComponent,
  codegenNativeCommands,
  type CodegenTypes,
  type HostComponent,
  type ViewProps,
} from 'react-native';

export type CameraReadyEvent = {
  cameraId: string;
};

export type PhotoCapturedEvent = {
  uri: string;
  path: string;
  fileName: string;
  size: CodegenTypes.Double;
};

export type CameraErrorEvent = {
  code: string;
  message: string;
};

export interface NativeProps extends ViewProps {
  active?: CodegenTypes.WithDefault<boolean, true>;
  facing?: CodegenTypes.WithDefault<'back' | 'front', 'back'>;
  flash?: CodegenTypes.WithDefault<'off' | 'on' | 'auto', 'off'>;
  resizeMode?: CodegenTypes.WithDefault<'cover' | 'contain', 'cover'>;
  captureMode?: CodegenTypes.WithDefault<
    'quality' | 'balance' | 'zero-lag',
    'balance'
  >;
  jpegQuality?: CodegenTypes.WithDefault<CodegenTypes.Float, 95>;

  onCameraReady?: CodegenTypes.DirectEventHandler<CameraReadyEvent>;
  /** Internal event used by LiteCameraView to resolve takePicture() Promise */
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

export default codegenNativeComponent<NativeProps>(
  'LiteCameraView'
) as HostComponent<NativeProps>;
