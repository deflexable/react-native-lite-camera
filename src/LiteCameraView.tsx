import { forwardRef, useImperativeHandle, useRef } from 'react';
import NativeCameraView, {
  Commands,
  type NativeProps,
} from './LiteCameraViewNativeComponent';

export interface CameraViewRef {
  takePicture(): void;
}

export const LiteCameraView = forwardRef<CameraViewRef, NativeProps>(
  (props, ref) => {
    const nativeRef = useRef<never>(null);

    useImperativeHandle(
      ref,
      () => ({
        takePicture() {
          if (nativeRef.current) {
            Commands.takePicture(nativeRef.current);
          }
        },
      }),
      []
    );

    return <NativeCameraView {...props} ref={nativeRef} />;
  }
);

LiteCameraView.displayName = 'LiteCameraView';
