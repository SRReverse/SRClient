package mobi.square.common.net.patch;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Patch;

/* JADX INFO: loaded from: classes2.dex */
public class PatchContainer implements ProtoConvertor<Patch.PatchContainerProto> {
    private List<PatchFile> files = new ArrayList();

    public interface Predicate {
        boolean test(PatchFile patchFile);
    }

    public static PatchContainer valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            Patch.PatchContainerProto proto = Patch.PatchContainerProto.parseFrom(data);
            PatchContainer instance = new PatchContainer();
            instance.fromProto(proto);
            return instance;
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void addFile(PatchFile file) {
        this.files.add(file);
    }

    public List<PatchFile> getFiles() {
        return this.files;
    }

    public void setFiles(List<PatchFile> files) {
        this.files.clear();
        this.files.addAll(files);
    }

    public boolean isEmpty() {
        return this.files.isEmpty();
    }

    public PatchFile get(String path) {
        if (path == null) {
            throw new IllegalArgumentException("path cannot be null");
        }
        String path2 = path.replace('\\', '/');
        for (PatchFile file : this.files) {
            String filePath = file.getPath();
            if (filePath != null && filePath.equals(path2)) {
                return file;
            }
        }
        return null;
    }

    public PatchFile get(int index) {
        return this.files.get(index);
    }

    public boolean contains(String path) {
        return get(path) != null;
    }

    public PatchContainer select(Predicate predicate) {
        if (predicate == null) {
            throw new IllegalArgumentException("predicate cannot be null");
        }
        PatchContainer container = new PatchContainer();
        for (PatchFile file : this.files) {
            if (predicate.test(file)) {
                container.addFile(file);
            }
        }
        return container;
    }

    public int size() {
        return this.files.size();
    }

    public String toString() {
        if (isEmpty()) {
            return "empty";
        }
        StringBuilder builder = new StringBuilder();
        Iterator<PatchFile> iterator = this.files.iterator();
        while (iterator.hasNext()) {
            PatchFile patchFile = iterator.next();
            builder.append(patchFile.toString());
            if (iterator.hasNext()) {
                builder.append('\n');
            }
        }
        return builder.toString();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Patch.PatchContainerProto proto) {
        reset();
        List<Patch.PatchFileProto> list = proto.getFilesList();
        for (Patch.PatchFileProto patchFileProto : list) {
            this.files.add(new PatchFile(patchFileProto));
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Patch.PatchContainerProto toProto() {
        Patch.PatchContainerProto.Builder builder = Patch.PatchContainerProto.newBuilder();
        for (PatchFile file : this.files) {
            builder.addFiles(file.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.files.clear();
    }
}
